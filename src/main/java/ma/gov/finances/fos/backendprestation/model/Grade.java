package ma.gov.finances.fos.backendprestation.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(columnDefinition = "NVARCHAR(255)")
    private String codeGrade;
    @Column(columnDefinition = "NVARCHAR(255)")
    private String grade;
    @Column(columnDefinition = "NVARCHAR(255)")
    private String echelle;
    @Column(columnDefinition = "NVARCHAR(255)")
    private String gradeSap;
    @Column(columnDefinition = "NVARCHAR(255)")
    private String corpsGrade;
}
