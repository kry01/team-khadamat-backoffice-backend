package ma.gov.finances.fos.backendprestation.dto;

import lombok.Data;

@Data
public class ChangePasswordRequest {
    private String ancienPassword;
    private String nouveauPassword;
}
