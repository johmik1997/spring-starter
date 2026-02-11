package starterProject.starter.ServiceImpl;

import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import starterProject.starter.Entity.Drug.DrugEntity;
import starterProject.starter.Repository.DrugRepository;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
@Service
@RequiredArgsConstructor
public class DrugExcelService {

    private final DrugRepository drugRepository;

    public void importDrugsFromExcel(MultipartFile file) throws Exception {
        List<DrugEntity> drugsToSave = new ArrayList<>();

        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rows = sheet.iterator();

            boolean isHeader = true;
            while (rows.hasNext()) {
                Row currentRow = rows.next();

                // Skip header row
                if (isHeader) {
                    isHeader = false;
                    continue;
                }

                // Read ID from first column (assuming it’s numeric)
                int id = (int) currentRow.getCell(0).getNumericCellValue();

                Optional<DrugEntity> existingOpt = drugRepository.findById((long) id);
                DrugEntity drug;

                if (existingOpt.isPresent()) {
                    // Update existing
                    drug = existingOpt.get();
                } else {
                    // Create new
                    drug = new DrugEntity();
                    drug.setId(id);
                }

                // Assuming Excel columns match in this order:
                // ID | Name | Dosage | Indications | Cautions | Interactions | Contraindications | Side Effects | Dose & Admin | Storage | Subcategories | Categories
                drug.setDrugName(getCellValue(currentRow.getCell(1)));
                drug.setDosage(getCellValue(currentRow.getCell(2)));
                drug.setIndications(getCellValue(currentRow.getCell(3)));
                drug.setCautions(getCellValue(currentRow.getCell(4)));
                drug.setDrug_interactions(getCellValue(currentRow.getCell(5)));
                drug.setContraindications(getCellValue(currentRow.getCell(6)));
                drug.setSide_effects(getCellValue(currentRow.getCell(7)));
                drug.setDose_and_administration(getCellValue(currentRow.getCell(8)));
                drug.setStorage(getCellValue(currentRow.getCell(9)));
                drug.setSubcategories(getCellValue(currentRow.getCell(10)));
                drug.setCategories(getCellValue(currentRow.getCell(11)));

                drugsToSave.add(drug);
            }
        }

        // Save all updates/new entries
        drugRepository.saveAll(drugsToSave);
    }

    private String getCellValue(Cell cell) {
        if (cell == null) return null;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf(cell.getNumericCellValue());
            default -> null;
        };
    }
}
