package com.skippit.service.product.yacht;

import com.skippit.model.product.yacht.YachtBuilder;
import com.skippit.model.product.yacht.YachtCategory;
import com.skippit.model.product.yacht.YachtModel;
import com.skippit.repository.product.yacht.YachtBuilderRepository;
import com.skippit.repository.product.yacht.YachtCategoryRepository;
import com.skippit.repository.product.yacht.YachtModelRepository;
import com.skippit.service.AbstractService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.UnaryOperator;

@Service(YachtModelService.SPRING_KEY)
public class YachtModelService extends AbstractService<YachtModel, YachtModelRepository>  {
    public static final String SPRING_KEY = "com.skippit.service.product.yacht.YachtModelService";

    private final YachtBuilderRepository builderRepository;
    private final YachtCategoryRepository categoryRepository;

    /**
     * Constructor
     *
     * @param repo Entity repository extending AbstractRepository
     * @param builderRepository YachtBuilderRepository
     * @param categoryRepository YachtCategoryRepository
     */
    @Autowired
    protected YachtModelService(
            YachtModelRepository repo,
            YachtBuilderRepository builderRepository,
            YachtCategoryRepository categoryRepository
    ) {
        super(repo);
        this.builderRepository = builderRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<YachtModel> saveModels(List<YachtModel> models) {

        UnaryOperator<YachtModel> fetchReferences = model -> model.toBuilder()
                .category(categoryRepository.getReferenceById(model.getCategory().getId()))
                .builder(builderRepository.getReferenceById(model.getBuilder().getId()))
                .build();

        return getRepo().saveAll(
                models.stream()
                .map(fetchReferences)
                .toList()
        );
    }

    public List<YachtCategory> saveCategories(List<YachtCategory> categories) {
        return categoryRepository.saveAll(categories);
    }

    public List<YachtBuilder> saveBuilders(List<YachtBuilder> builders) {
        return builderRepository.saveAll(builders);
    }
}
