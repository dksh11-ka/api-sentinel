package com.apisentinel.api_sentinal.Service;

import com.apisentinel.api_sentinal.Repository.EndpointRepository;
import com.apisentinel.api_sentinal.Repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import com.apisentinel.api_sentinal.Entity.Endpoint;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EndpointServiceTest {

    @Mock
    private EndpointRepository endpointRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EndpointService endpointService;

    @Test
    void testDeleteEndpointById() {

        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("test@example.com");

        SecurityContextHolder.setContext(securityContext);
        Endpoint endpoint = new Endpoint();
        endpoint.setId(1L);
        endpoint.setName("Test API");
        endpoint.setUrl("https://example.com");
        endpoint.setActive(true);

        when(endpointRepository.findByIdAndUser_Email(1L, "test@example.com"))
                .thenReturn(Optional.of(endpoint));
        boolean result = endpointService.deleteEndpointById(1L);

        assertTrue(result);
        verify(endpointRepository).delete(endpoint);

    }
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }
    @Test
    void testDeleteEndpointById_NotFound() {
        Authentication authentication = mock(Authentication.class);
        SecurityContext securityContext = mock(SecurityContext.class);

        when(securityContext.getAuthentication()).thenReturn(authentication);
        when(authentication.getName()).thenReturn("test@example.com");

        SecurityContextHolder.setContext(securityContext);
        when(endpointRepository.findByIdAndUser_Email(1L, "test@example.com"))
                .thenReturn(Optional.empty());
        boolean result = endpointService.deleteEndpointById(1L);
        assertFalse(result);
        verify(endpointRepository, never()).delete(any(Endpoint.class));
    }

    }