package starterProject.starter.Dto.Request;
import jakarta.xml.bind.annotation.*;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@XmlRootElement(name = "drugs") // Root element in XML
@XmlAccessorType(XmlAccessType.FIELD)
public class DrugListDTO {

    @XmlElement(name = "drug") // Single drug tag inside root
    private List<DrugDTO> drugs;

    @Getter
    @Setter
    @XmlAccessorType(XmlAccessType.FIELD)
    public static class DrugDTO {
        @XmlElement(name = "drug_name")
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
    }
}
