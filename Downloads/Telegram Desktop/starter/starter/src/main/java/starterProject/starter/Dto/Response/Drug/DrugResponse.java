package starterProject.starter.Dto.Response.Drug;

import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class DrugResponse {
    private String drugName;

    private String dosage;

    private String indications;

    private String cautions;

    private String drug_interactions;

    private String contraindications;

    private String side_effects;

    private String dose_and_administration;

    private String storage;

    private String subcategories;

    private String categories;
    private long totalPages;

}
