package com.apisentinel.api_sentinal.Dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;

public class EndpointRequestDto {
    @NotBlank(message = "Name cannot be blank")
    private String name;
    @NotBlank
    @Pattern(
            regexp = "https?://.+",
            message = "URL must start with http:// or https://"
    )
    private String url;

    public EndpointRequestDto() {
    }

    public EndpointRequestDto(String name, String url) {
        this.name = name;
        this.url = url;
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
