package ru.itmo.gymbro.profile.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import lombok.Getter;

@Schema(example = "{\"sports\":[{\"sportId\":1,\"level\":\"BEGINNER\"}]}")
@Getter
public class ProfileSportsWriteRequest {

    @NotNull
    @Size(max = 20)
    private List<@NotNull @Valid ProfileSportItem> sports;
}
