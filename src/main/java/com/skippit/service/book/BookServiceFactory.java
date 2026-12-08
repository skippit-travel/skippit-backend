package com.skippit.service.book;

import com.skippit.model.product.ProductType;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class BookServiceFactory {
    private static final Map<ProductType, BookService> cache = new EnumMap<>(ProductType.class);

    private BookServiceFactory(List<BookService> services) {
        for ( BookService service : services ) {
            service.getTypes()
                    .forEach(type -> cache.put(type, service));
        }
    }

    public static BookService get(ProductType type) {
        return cache.get(type);
    }
}
