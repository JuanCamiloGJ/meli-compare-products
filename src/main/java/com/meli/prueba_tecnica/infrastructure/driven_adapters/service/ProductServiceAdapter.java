package com.meli.prueba_tecnica.infrastructure.driven_adapters.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.domain.models.ProductFilter;
import com.meli.prueba_tecnica.domain.models.gateways.ProductGateway;

@Service
public class ProductServiceAdapter implements ProductGateway {
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final String DATA_PATH = "data/products.json";

    @Override
    public Optional<Product> getProductById(String id) {
        return loadProducts()
                .stream()
                .filter(p -> p.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Product> getProductsByIds(List<String> ids) {
        Set<String> idSet = new HashSet<>(ids);
        return loadProducts()
                .stream()
                .filter(p -> idSet.contains(p.getId()))
                .toList();
    }

    @Override
    public List<Product> searchProducts(ProductFilter filter) {
        List<Product> products = loadProducts();

        Stream<Product> filteredStream = products.stream()
                .filter(p -> matchesSearchCriteria(p, filter))
                .filter(p -> matchesPriceCriteria(p, filter))
                .filter(p -> matchesBrandCriteria(p, filter))
                .filter(p -> matchesSpecificationCriteria(p, filter));

        // Aplicar ordenamiento
        if (filter.getSort() != null && !filter.getSort().isEmpty()) {
            Comparator<Product> comparator = buildComparator(filter.getSort());
            if (comparator != null) {
                filteredStream = filteredStream.sorted(comparator);
            }
        }

        // Recopilar resultados y aplicar paginación
        List<Product> filteredProducts = filteredStream.toList();
        return applyPagination(filteredProducts, filter.getPage(), filter.getSize());
    }

    private boolean matchesSearchCriteria(Product product, ProductFilter filter) {
        if (filter.getSearch() == null || filter.getSearch().isEmpty()) {
            return true;
        }
        String searchLower = filter.getSearch().toLowerCase();
        return product.getNombre().toLowerCase().contains(searchLower) ||
               product.getDescripcion().toLowerCase().contains(searchLower);
    }

    private boolean matchesPriceCriteria(Product product, ProductFilter filter) {
        if (filter.getMinPrice() != null && product.getPrecio() < filter.getMinPrice()) {
            return false;
        }
        if (filter.getMaxPrice() != null && product.getPrecio() > filter.getMaxPrice()) {
            return false;
        }
        return true;
    }

    private boolean matchesBrandCriteria(Product product, ProductFilter filter) {
        if (filter.getBrand() == null || filter.getBrand().isEmpty()) {
            return true;
        }
        return filter.getBrand().equalsIgnoreCase(product.getMarca());
    }

    private boolean matchesSpecificationCriteria(Product product, ProductFilter filter) {
        if (filter.getCpu() != null && !filter.getCpu().isEmpty()) {
            String productCpu = product.getEspecificaciones().getOrDefault("cpu", "");
            if (!filter.getCpu().equalsIgnoreCase(productCpu)) {
                return false;
            }
        }
        if (filter.getRam() != null && !filter.getRam().isEmpty()) {
            String productRam = product.getEspecificaciones().getOrDefault("ram", "");
            if (!filter.getRam().equalsIgnoreCase(productRam)) {
                return false;
            }
        }
        return true;
    }

    private Comparator<Product> buildComparator(String sort) {
        String[] sortFields = sort.split(",");
        Comparator<Product> comparator = null;

        for (String field : sortFields) {
            boolean desc = field.startsWith("-");
            String key = desc ? field.substring(1) : field;

            Comparator<Product> fieldComparator = getFieldComparator(key);
            if (fieldComparator != null) {
                if (desc) {
                    fieldComparator = fieldComparator.reversed();
                }
                comparator = (comparator == null) ? fieldComparator : comparator.thenComparing(fieldComparator);
            }
        }
        return comparator;
    }

    private Comparator<Product> getFieldComparator(String field) {
        return switch (field) {
            case "price" -> Comparator.comparing(Product::getPrecio);
            case "rating" -> Comparator.comparing(Product::getCalificacion);
            default -> null;
        };
    }

    private List<Product> applyPagination(List<Product> products, int page, int size) {
        int fromIndex = Math.max((page - 1) * size, 0);
        int toIndex = Math.min(fromIndex + size, products.size());

        if (fromIndex >= products.size()) {
            return Collections.emptyList();
        }

        return products.subList(fromIndex, toIndex);
    }

    @Override
    public Set<String> getAttributeValues(String attribute) {
        return loadProducts()
                .stream()
                .map(p -> getAttributeValue(p, attribute))
                .filter(Objects::nonNull)
                .filter(this::isValidAttributeValue)
                .collect(Collectors.toSet());
    }

    /**
     * Obtiene el valor de un atributo específico del producto
     * Maneja tanto atributos directos (marca, categoria) como especificaciones
     */
    private String getAttributeValue(Product product, String attribute) {
        return switch (attribute.toLowerCase()) {
            case "marca" -> product.getMarca();
            case "categoria" -> product.getCategoria();
            default -> product.getEspecificaciones() != null ?
                      product.getEspecificaciones().get(attribute) : null;
        };
    }

    @Override
    public Set<String> getComparableAttributes(List<Product> products) {
        // Contar cuántos productos tienen valores válidos para cada atributo
        Map<String, Integer> attributeValidCount = new HashMap<>();

        for (Product product : products) {
            if (product.getEspecificaciones() != null) {
                for (Map.Entry<String, String> spec : product.getEspecificaciones().entrySet()) {
                    String key = spec.getKey();
                    String value = spec.getValue();

                    // Solo contar si el valor es válido (no N/A, no nulo, no vacío)
                    if (isValidAttributeValue(value)) {
                        attributeValidCount.put(key, attributeValidCount.getOrDefault(key, 0) + 1);
                    }
                }
            }
        }

        // Solo retornar atributos que tengan valores válidos en al menos 2 productos
        return attributeValidCount.entrySet().stream()
                .filter(entry -> entry.getValue() >= 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());
    }

    /**
     * Verifica si un valor de atributo es válido para comparación
     */
    private boolean isValidAttributeValue(String value) {
        return value != null &&
               !value.trim().isEmpty() &&
               !"N/A".equalsIgnoreCase(value.trim()) &&
               !"n/a".equalsIgnoreCase(value.trim()) &&
               !"-".equals(value.trim());
    }

    private List<Product> loadProducts() throws ProductException {
        ClassPathResource resource = new ClassPathResource(DATA_PATH);
        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, new TypeReference<>() {});
        } catch (IOException e) {
            throw new ProductException("Productos no encontrados");
        }
    }
}
