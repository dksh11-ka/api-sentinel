    package com.apisentinel.api_sentinal.Scheduler;


    import com.apisentinel.api_sentinal.Entity.Endpoint;
    import com.apisentinel.api_sentinal.Repository.EndpointRepository;
    import com.apisentinel.api_sentinal.Service.HeathCheckResultsService;
    import jakarta.annotation.PreDestroy;
    import org.slf4j.LoggerFactory;
    import org.springframework.scheduling.annotation.Scheduled;
    import org.springframework.stereotype.Component;

    import java.util.concurrent.*;

    import java.util.ArrayList;
    import java.util.List;
    import java.util.concurrent.atomic.AtomicBoolean;
    import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
    import org.slf4j.Logger;
    @Component
    @ConditionalOnProperty(
            name = "api.sentinel.scheduler.enabled",
            havingValue = "true",
            matchIfMissing = true
    )
    public class HealthCheckScheduler {

        private static final Logger logger =
                 LoggerFactory.getLogger(HealthCheckScheduler.class);
        private final ExecutorService executorService = new ThreadPoolExecutor(
                5,
                5,
                0,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(100),
                (task, executor) -> {
                    logger.error(
                            "Health check task rejected. Executor is full or shutting down."
                    );

                    throw new RejectedExecutionException(
                            "Health check task could not be submitted"
                    );
                }
        );

        private final EndpointRepository endpointRepository;
        private final HeathCheckResultsService heathCheckResultsService;

        public HealthCheckScheduler(EndpointRepository endpointRepository, HeathCheckResultsService heathCheckResultsService) {
            this.endpointRepository = endpointRepository;
            this.heathCheckResultsService = heathCheckResultsService;
        }
        private final AtomicBoolean isRunning = new AtomicBoolean(false);
        @Scheduled(fixedRateString = "${api.sentinel.scheduler.interval}")
        public void runHealthCheckScheduler(){
            if(!isRunning.compareAndSet(false, true)){
                logger.warn("Previous health check cycle is running. Skipping this cycle");
                return;
            }
            List<Endpoint> list;

            try {
                list = endpointRepository.findAllByIsActiveTrue();
            } catch (Exception e) {
                logger.error("Failed to fetch active endpoints", e);
                isRunning.set(false);
                return;
            }
            logger.info("Starting scheduled health checks for {} active endpoints", list.size());
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            try {
                for (int i = 0; i < list.size(); i++) {
                    Endpoint endpoint = list.get(i);

                    try {
                        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                            logger.info(
                                    "Checking endpoint ID: {} on thread: {}",
                                    endpoint.getId(),
                                    Thread.currentThread().getName()
                            );

                            try {
                                heathCheckResultsService.performHealthCheckScheduler(endpoint);
                            } catch (Exception e) {
                                logger.error(
                                        "Health check failed for endpoint ID: {}",
                                        endpoint.getId(),
                                        e
                                );
                            }
                        }, executorService);

                        futures.add(future);

                    } catch (RejectedExecutionException e) {
                        logger.error(
                                "Could not schedule health check for endpoint ID: {}",
                                endpoint.getId(),
                                e
                        );
                    }
                }
            } catch (Exception e) {
                logger.error("Failed to submit health check tasks", e);
            }
            CompletableFuture.allOf(
                    futures.toArray(new CompletableFuture<?>[0])
            ).whenComplete((result, exception) -> {
                try {
                    if (exception != null) {
                        logger.error("Health check cycle completed with errors", exception);
                    } else {
                        logger.info("Scheduled health check cycle completed");
                    }
                } finally {
                    isRunning.set(false);
                }
            });
    }
        @PreDestroy
        public void shutdownExecutor() {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            }catch (InterruptedException e){
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

