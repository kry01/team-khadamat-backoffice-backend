package ma.gov.finances.fos.backendprestation.service;

import com.hierynomus.msdtyp.AccessMask;
import com.hierynomus.mssmb2.SMB2CreateDisposition;
import com.hierynomus.mssmb2.SMB2ShareAccess;
import com.hierynomus.smbj.SMBClient;
import com.hierynomus.smbj.auth.AuthenticationContext;
import com.hierynomus.smbj.connection.Connection;
import com.hierynomus.smbj.session.Session;
import com.hierynomus.smbj.share.DiskShare;
import com.hierynomus.smbj.share.File;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumSet;

@Service
@ConditionalOnProperty(name = "storage.mode", havingValue = "smb")
public class SmbScanDocumentStorage implements ScanDocumentStorage {

    @Value("${smb.host}")      private String host;
    @Value("${smb.share}")     private String shareName;
    @Value("${smb.domain}")    private String domain;
    @Value("${smb.username}")  private String username;
    @Value("${smb.password}")  private String password;
    @Value("${smb.base-path:}") private String basePath;

    private final SMBClient client = new SMBClient();   // thread-safe, réutilisable

    @PreDestroy
    void fermer() { client.close(); }

    @Override
    public Resource charger(String sousDossier, String nomFichier) throws IOException {
        String chemin = ((basePath.isEmpty() ? "" : basePath + "\\")
                + sousDossier + "\\" + nomFichier).replace('/', '\\');
        if (sousDossier.contains("..") || nomFichier.contains("..")) {
            throw new SecurityException("Chemin invalide");
        }

        try (Connection connection = client.connect(host)) {
            Session session = connection.authenticate(
                    new AuthenticationContext(username, password.toCharArray(), domain));

            try (DiskShare share = (DiskShare) session.connectShare(shareName);
                 File fichier = share.openFile(chemin,
                         EnumSet.of(AccessMask.GENERIC_READ), null,
                         SMB2ShareAccess.ALL, SMB2CreateDisposition.FILE_OPEN, null);
                 InputStream in = fichier.getInputStream()) {

                return new ByteArrayResource(in.readAllBytes());
            }
        }
    }
}