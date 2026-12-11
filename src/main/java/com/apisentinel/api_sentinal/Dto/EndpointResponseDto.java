package com.apisentinel.api_sentinal.Dto;

public class EndpointResponseDto {
    private Long id;
    private String name;
    private String url;
    private boolean active;

    public EndpointResponseDto(boolean active, Long id, String name, String url) {
        this.active = active;
        this.id = id;
        this.name = name;
        this.url = url;
    }

    public EndpointResponseDto() {
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
