
package com.apisentinel.api_sentinal.Service;

import com.apisentinel.api_sentinal.Dto.EndpointRequestDto;
import com.apisentinel.api_sentinal.Dto.EndpointResponseDto;
import com.apisentinel.api_sentinal.Entity.Endpoint;
import com.apisentinel.api_sentinal.Entity.User;
import com.apisentinel.api_sentinal.Exception.ResourceNotFoundException;
import com.apisentinel.api_sentinal.Repository.EndpointRepository;
import com.apisentinel.api_sentinal.Repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EndpointService {

    private final EndpointRepository endpointRepository;
    private final UserRepository userRepository;

    public EndpointService(EndpointRepository endpointRepository,
                           UserRepository userRepository) {
        this.endpointRepository = endpointRepository;
        this.userRepository = userRepository;
    }

    public EndpointResponseDto createEndpoint(EndpointRequestDto endpointRequestDto) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Endpoint endpoint = DtoToEntityEndpoint(endpointRequestDto);
        endpoint.setUser(user);

        Endpoint savedEndpoint = endpointRepository.save(endpoint);

        return endpointToDto(savedEndpoint);
    }

    public Optional<EndpointResponseDto> getEndpointById(Long id) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return endpointRepository.findByIdAndUser_Email(id, email)
                .map(this::endpointToDto);
    }

    public boolean deleteEndpointById(Long id) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        Optional<Endpoint> endpoint =
                endpointRepository.findByIdAndUser_Email(id, email);

        if (endpoint.isEmpty()) {
            return false;
        }

        endpointRepository.delete(endpoint.get());
        return true;
    }

    public Optional<EndpointResponseDto> updateEndpoint(
            EndpointRequestDto endpointRequestDto, Long id) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        Optional<Endpoint> existing =
                endpointRepository.findByIdAndUser_Email(id, email);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        Endpoint endpoint = DtoToEntityEndpoint(endpointRequestDto);
        Endpoint prev = existing.get();

        prev.setName(endpoint.getName());
        prev.setUrl(endpoint.getUrl());

        Endpoint savedEndpoint = endpointRepository.save(prev);

        return Optional.of(endpointToDto(savedEndpoint));
    }

    private Endpoint DtoToEntityEndpoint(EndpointRequestDto endpointRequestDto) {

        Endpoint endpoint = new Endpoint();

        endpoint.setName(endpointRequestDto.getName());
        endpoint.setUrl(endpointRequestDto.getUrl());
        endpoint.setActive(true);

        return endpoint;
    }

    public List<EndpointResponseDto> getAllEndpoint() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return endpointRepository.findAllByUser_Email(email)
                .stream()
                .map(this::endpointToDto)
                .toList();
    }

    public Optional<EndpointResponseDto> disableEndpoints(Long id) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        Optional<Endpoint> endpoint =
                endpointRepository.findByIdAndUser_Email(id, email);

        if (endpoint.isEmpty()) {
            return Optional.empty();
        }

        endpoint.get().setActive(false);

        Endpoint savedEndpoint = endpointRepository.save(endpoint.get());

        return Optional.of(endpointToDto(savedEndpoint));
    }

    public Optional<EndpointResponseDto> enableEndpoints(Long id) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        Optional<Endpoint> endpoint =
                endpointRepository.findByIdAndUser_Email(id, email);

        if (endpoint.isEmpty()) {
            return Optional.empty();
        }

        endpoint.get().setActive(true);

        Endpoint savedEndpoint = endpointRepository.save(endpoint.get());

        return Optional.of(endpointToDto(savedEndpoint));
    }

    private EndpointResponseDto endpointToDto(Endpoint endpoint) {

        EndpointResponseDto dto = new EndpointResponseDto();

        dto.setId(endpoint.getId());
        dto.setName(endpoint.getName());
        dto.setUrl(endpoint.getUrl());
        dto.setActive(endpoint.isActive());

        return dto;
    }
}
