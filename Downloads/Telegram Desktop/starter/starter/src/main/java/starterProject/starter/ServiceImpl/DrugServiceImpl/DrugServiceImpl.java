package starterProject.starter.ServiceImpl.DrugServiceImpl;

import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import starterProject.starter.Dto.Response.Drug.DrugResponse;
import starterProject.starter.Dto.Response.PaginatedResponse.PaginatedResponse;
import starterProject.starter.Entity.Drug.DrugEntity;
import starterProject.starter.Repository.DrugRepository;
import starterProject.starter.Service.User.DrugService;

import java.util.ArrayList;
import java.util.List;

@Service
public class DrugServiceImpl implements DrugService {
    private final DrugRepository drugRepository;
    public DrugServiceImpl(DrugRepository drugRepository) {
        this.drugRepository = drugRepository;
    }

    @Override
    public List<DrugResponse> searchDrugs(String searchKey, int page, int limit) {
        if (page > 0) page = page - 1;
        String[] searchKeys = searchKey.split(" ");

        Pageable pageableRequest = PageRequest.of(page, limit, Sort.by("id").descending());
        int countSpaces = StringUtils.countOccurrencesOf(searchKey, " ");

        Page<DrugEntity> DrugsPage = null;
        if (countSpaces == 0) {
            DrugsPage = drugRepository.findByDrugNameContainingIgnoreCaseOrSubcategoriesContainingIgnoreCaseOrCategoriesContainingIgnoreCase(
                    searchKey, searchKey, searchKey, pageableRequest);
        } else if (countSpaces == 1 && searchKeys.length >= 2) {
            DrugsPage = drugRepository.findByDrugNameContainingIgnoreCaseAndCategoriesContainingIgnoreCase(
                    searchKeys[0], searchKeys[1], pageableRequest);
        } else if (countSpaces == 2 && searchKeys.length >= 3) {
            DrugsPage = drugRepository.findByDrugNameContainingIgnoreCaseAndCategoriesContainingIgnoreCaseAndSubcategoriesContainingIgnoreCase(
                    searchKeys[0], searchKeys[1], searchKeys[2], pageableRequest);
        } else {
            DrugsPage = Page.empty(pageableRequest); // fallback or return empty if malformed input
        }
        assert DrugsPage != null;
        int totalPages = DrugsPage.getTotalPages();
        List<DrugEntity> drugs = DrugsPage.getContent();
        List<DrugResponse> drugResponse = new ArrayList<>();

        for (DrugEntity u : drugs) {
            DrugResponse ur = new DrugResponse();

            if (drugResponse.isEmpty())
                ur.setTotalPages(totalPages);
            BeanUtils.copyProperties(u, ur);
            drugResponse.add(ur);
        }

        return drugResponse;
    }


    @Override
    public PaginatedResponse<DrugResponse> getAllDrugs(String search, Pageable pageable) {
        return search != null ? getDrugsWithSearch(search, pageable) :
                getAllDrugs(pageable);
    }

    private PaginatedResponse<DrugResponse> getDrugsWithSearch(String search, Pageable pageable) {

        Page<DrugEntity> drugsPage = drugRepository.findByDrugNameContainingIgnoreCaseAndCategoriesContainingIgnoreCase(search,search,pageable);

        List<DrugResponse> drugResponseList = drugsPage.stream()
                .map(this::mapToResponse)
                .toList();

        return new PaginatedResponse<>(
                drugResponseList,
                drugsPage.getTotalElements(),
                drugsPage.getTotalPages(),
                drugsPage.getNumber(),
                drugsPage.getSize()
        );
    }

    private PaginatedResponse<DrugResponse> getAllDrugs(Pageable pageable) {

        Page<DrugEntity> drugsPage = drugRepository.findAll(pageable);
        System.out.println("total Drugs"+drugsPage.getSize());
        List<DrugResponse> drugResponseList = drugsPage.stream()
                .map(this::mapToResponse)
                .toList();

        return PaginatedResponse.fromPage(new PageImpl<>(drugResponseList,drugsPage.getPageable(),drugResponseList.size()));

    }

//    @Override
//    public PaginatedResponse<DrugResponse> getAllDrugs(){
//        List<DrugEntity> drugs = drugRepository.findAll();
//        return  drugs.stream().map(this::mapToResponse).collect(Collectors.toList());
//    }
    private DrugResponse mapToResponse(DrugEntity entity) {
        DrugResponse response = new DrugResponse();
        response.setDrugName(entity.getDrugName());
        response.setDosage(entity.getDosage());
        response.setIndications(entity.getIndications());
        response.setCautions(entity.getCautions());
        response.setCategories(entity.getCategories());
        response.setSubcategories(entity.getSubcategories());
        response.setDose_and_administration(entity.getDose_and_administration());
        response.setDrug_interactions(entity.getDrug_interactions());
        response.setContraindications(entity.getContraindications());
        response.setSide_effects(entity.getSide_effects());
        response.setStorage(entity.getStorage());

        return response;
    }

}