package starterProject.starter.Entity.Drug;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "drugs")
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class DrugEntity  {

    @Id
    private int id;

    @Column(name = "drug_name")
    private String drugName;

    @Column(columnDefinition = "TEXT")
    private String dosage;
    @Column(columnDefinition = "TEXT")
    private String indications;

    @Column(columnDefinition = "TEXT")
    private String cautions;

    @Column(columnDefinition = "TEXT")
    private String drug_interactions;

    @Column(columnDefinition = "TEXT")
    private String contraindications;

    @Column(columnDefinition = "TEXT")
    private String side_effects;

    @Column(columnDefinition = "TEXT")
    private String dose_and_administration;

    @Column(columnDefinition = "TEXT")
    private String storage;

    @Column(columnDefinition = "TEXT")
    private String subcategories;

    @Column(columnDefinition = "TEXT")
    private String categories;


}
