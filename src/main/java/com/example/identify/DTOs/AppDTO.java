package com.example.identify.DTOs;

import com.example.identify.Enums.AppType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.hibernate.validator.constraints.URL;

import java.util.List;

@Data
public class AppDTO {

    @NotBlank
    String name;
    List<@NotBlank @URL @Pattern(regexp = "^https?://.*", flags = Pattern.Flag.CASE_INSENSITIVE) String> redirectURIs;

    AppType type;
}
