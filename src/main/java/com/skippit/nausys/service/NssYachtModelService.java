package com.skippit.nausys.service;

import com.skippit.nausys.model.NssYachtBuilder;
import com.skippit.nausys.model.NssYachtCategory;
import com.skippit.nausys.model.NssYachtModel;
import com.skippit.nausys.repository.NssYachtBuilderRepository;
import com.skippit.nausys.repository.NssYachtCategoryRepository;
import com.skippit.nausys.repository.NssYachtModelRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(NssYachtModelService.SPRING_KEY)
public class NssYachtModelService extends AbstractService<NssYachtModel, NssYachtModelRepository>  {
    public static final String SPRING_KEY = "com.skippit.nausys.service.NssYachtModelService";

    private final NssYachtBuilderRepository builderRepository;
    private final NssYachtCategoryRepository categoryRepository;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     * @param builderRepository YachtBuilderRepository
     * @param categoryRepository YachtCategoryRepository
     */
    @Autowired
    protected NssYachtModelService(
            NssYachtModelRepository repo,
            NssYachtBuilderRepository builderRepository,
            NssYachtCategoryRepository categoryRepository
    ) {
        super(repo);
        this.builderRepository = builderRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<NssYachtModel> saveModels(List<NssYachtModel> models) {

        UnaryOperator<NssYachtModel> fetchReferences = model -> model.toBuilder()
                .category(categoryRepository.getReferenceById(model.getCategory().getId()))
                .builder(builderRepository.getReferenceById(model.getBuilder().getId()))
                .build();

        return getRepo().saveAll(
                models.stream()
                .map(fetchReferences)
                .toList()
        );
    }

    public List<NssYachtCategory> saveCategories(List<NssYachtCategory> categories) {
        return categoryRepository.saveAll(categories);
    }

    public List<NssYachtBuilder> saveBuilders(List<NssYachtBuilder> builders) {
        return builderRepository.saveAll(builders);
    }
}
