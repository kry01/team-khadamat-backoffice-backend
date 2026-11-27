package ma.gov.finances.fos.backendprestation.dto;

import lombok.Data;

@Data
public class PermissionsResponse {
    private boolean peutRejeterOuSelectionner;
    private boolean peutGenererOV;
    private boolean peutConsulter;
    private boolean peutExporter;
    private boolean estAdmin;

    public PermissionsResponse(boolean b, boolean b1, boolean b2, boolean b3, boolean b4) {
        this.peutRejeterOuSelectionner=b;
        this.peutGenererOV=b1;
        this.peutConsulter=b2;
        this.peutExporter=b3;
        this.estAdmin=b4;
    }
}
