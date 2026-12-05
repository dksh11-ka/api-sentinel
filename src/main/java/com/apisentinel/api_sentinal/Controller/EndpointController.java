package com.apisentinel.api_sentinal.Controller;

import com.apisentinel.api_sentinal.Dto.EndpointRequestDto;
import com.apisentinel.api_sentinal.Entity.Endpoint;
import com.apisentinel.api_sentinal.Service.EndpointService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
public class EndpointController {

    private final EndpointService endpointService;

    public EndpointController(EndpointService endpointService) {
        this.endpointService = endpointService;
    }

    @PostMapping("/api/v1/endpoints")
    public ResponseEntity<Endpoint> createEndpoint(@Valid @RequestBody EndpointRequestDto
                                                           endpointRequestDto) {
        Endpoint endpoint = endpointService.createEndpoint(endpointRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(endpoint);

    }

    @GetMapping("/api/v1/endpoints/{id}")
    public ResponseEntity<Endpoint> getEndpointById(@PathVariable Long id) {

        Optional<Endpoint> endpoint = endpointService.getEndpointById(id);

        if (endpoint.isEmpty()) {
            return ResponseEntity.notFound().build();
        } else {
            return ResponseEntity.ok(endpoint.get());
        }
    }

    @PutMapping("/api/v1/endpoints/{id}")
    public ResponseEntity<Endpoint> updateEndpoint(@PathVariable Long id, @Valid @RequestBody EndpointRequestDto
            endpointRequestDto) {
        Optional<Endpoint> endpoint = endpointService.updateEndpoint(endpointRequestDto, id);
        if (endpoint.isEmpty()) {
           return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(endpoint.get());
    }
    @DeleteMapping("/api/v1/endpoints/{id}")
    public ResponseEntity<Void> deleteEndpoint(@PathVariable Long id){
        boolean endpoint = endpointService.deleteEndpointById(id);
        if(!endpoint){
           return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/api/v1/endpoints")
    public ResponseEntity<List<Endpoint>> getAllEndpoints(){
        List<Endpoint> endpointList = endpointService.getAllEndpoint();


        return ResponseEntity.ok(endpointList);

    }
    @PatchMapping("/api/v1/endpoints/{id}/disable")
    public ResponseEntity<Endpoint> disableEndpoints(@PathVariable Long id){
        Optional<Endpoint> endpoint = endpointService.disableEndpoints(id);

        if(endpoint.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(endpoint.get());
    }
    @PatchMapping("/api/v1/endpoints/{id}/enable")
    public ResponseEntity<Endpoint> enableEndpoints(@PathVariable Long id){
        Optional<Endpoint> endpoint = endpointService.enableEndpoints(id);

        if(endpoint.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(endpoint.get());
    }


}
