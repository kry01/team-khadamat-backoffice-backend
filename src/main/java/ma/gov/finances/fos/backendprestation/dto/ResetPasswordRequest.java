package ma.gov.finances.fos.backendprestation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResetPasswordRequest {
    @NotBlank
    @Size(min = 12, max = 72)
    private String nouveauPassword;
}