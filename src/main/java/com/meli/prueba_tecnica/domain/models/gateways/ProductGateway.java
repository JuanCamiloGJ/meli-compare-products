package com.meli.prueba_tecnica.domain.models.gateways;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.meli.prueba_tecnica.domain.exceptions.ProductException;
import com.meli.prueba_tecnica.domain.models.Product;
import com.meli.prueba_tecnica.domain.models.ProductFilter;

/**
 * Gateway para el acceso a datos de productos.
 *
 * <p>Esta interfaz define el contrato para el acceso a datos de productos,
 * siguiendo el patrón Gateway para separar la lógica de negocio de la
 * persistencia de datos. Permite obtener, filtrar y analizar productos
 * sin exponer los detalles de implementación del almacenamiento.</p>
 *
 * <p>Las implementaciones de esta interfaz pueden usar diferentes fuentes
 * de datos como archivos JSON, bases de datos relacionales, APIs externas, etc.
 * Todas las excepciones de infraestructura deben ser capturadas y convertidas
 * a excepciones del dominio para mantener la independencia de capas.</p>
 *
 * @author Prueba Técnica MercadoLibre
 * @version 1.0
 * @since 1.0
 */
public interface ProductGateway {

    /**
     * Obtiene un producto específico por su identificador único.
     *
     * @param id el identificador único del producto, no puede ser null
     * @return un {@link Optional} que contiene el producto si existe,
     *         o {@link Optional#empty()} si no se encuentra
     * @throws ProductException si el id es null/vacío o hay error al acceder a los datos
     *
     * @see Product
     * @since 1.0
     */
    Optional<Product> getProductById(String id) throws ProductException;

    /**
     * Obtiene múltiples productos por sus identificadores únicos.
     *
     * <p>Este método es útil para obtener varios productos de una vez,
     * como en el caso de comparaciones de productos. Solo retorna los
     * productos que existen; los IDs no encontrados son ignorados silenciosamente.</p>
     *
     * @param ids lista de identificadores únicos de productos, no puede ser null
     * @return una lista de productos encontrados, puede estar vacía si ningún ID existe
     * @throws ProductException si la lista de ids es null o hay error al acceder a los datos
     *
     * @see Product
     * @since 1.0
     */
    List<Product> getProductsByIds(List<String> ids) throws ProductException;

    /**
     * Busca productos aplicando múltiples criterios de filtrado, ordenamiento y paginación.
     *
     * <p>Este método permite realizar búsquedas complejas combinando diferentes criterios:
     * <ul>
     *   <li>Búsqueda por texto en nombre y descripción</li>
     *   <li>Filtros por rango de precios</li>
     *   <li>Filtros por marca</li>
     *   <li>Filtros por especificaciones técnicas (CPU, RAM, etc.)</li>
     *   <li>Ordenamiento por precio o calificación (ascendente/descendente)</li>
     *   <li>Paginación para manejar grandes volúmenes de datos</li>
     * </ul></p>
     *
     * @param filter objeto que encapsula todos los criterios de búsqueda y filtrado,
     *               no puede ser null
     * @return una lista paginada de productos que cumplen con los criterios especificados,
     *         puede estar vacía si no hay coincidencias
     * @throws ProductException si el filtro es null o hay error al acceder a los datos
     *
     * @see ProductFilter
     * @see Product
     * @since 1.0
     */
    List<Product> searchProducts(ProductFilter filter) throws ProductException;

    /**
     * Obtiene todos los valores únicos y válidos para un atributo específico.
     *
     * <p>Este método es útil para construir interfaces de usuario dinámicas,
     * como listas desplegables de filtros. Maneja tanto atributos directos del
     * producto (marca, categoría) como especificaciones técnicas (CPU, RAM, etc.).</p>
     *
     * <p>Solo retorna valores que se consideren válidos para comparación,
     * excluyendo valores como "N/A", null, vacíos o guiones.</p>
     *
     * @param attribute el nombre del atributo del cual obtener los valores únicos.
     *                  Ejemplos: "marca", "categoria", "cpu", "ram", "almacenamiento"
     * @return un conjunto de valores únicos para el atributo especificado,
     *         puede estar vacío si no existen valores válidos
     * @throws ProductException si el atributo es null/vacío o hay error al acceder a los datos
     *
     * @see Product
     * @since 1.0
     */
    Set<String> getAttributeValues(String attribute) throws ProductException;

    /**
     * Determina qué atributos son realmente comparables entre una lista de productos.
     *
     * <p>Este método analiza las especificaciones de los productos proporcionados
     * y determina cuáles atributos tienen valores válidos en al menos dos productos,
     * lo que los hace útiles para comparaciones.</p>
     *
     * <p>Los atributos con valores "N/A", null, vacíos o guiones no se consideran
     * comparables. Solo se incluyen atributos que permitan una comparación
     * significativa entre productos.</p>
     *
     * <p>Este método no accede a fuentes de datos externas, por lo que no lanza
     * {@link ProductException} relacionada con acceso a datos.</p>
     *
     * @param products lista de productos a analizar para determinar atributos comparables,
     *                 no puede ser null
     * @return un conjunto de nombres de atributos que son comparables entre los productos,
     *         puede estar vacío si no hay atributos comparables
     * @throws ProductException si la lista de productos es null
     *
     * @see Product
     * @since 1.0
     */
    Set<String> getComparableAttributes(List<Product> products) throws ProductException;

}
