package ma.gov.finances.fos.backendprestation.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String username;
    private String password;
}