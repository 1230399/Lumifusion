package repository.interfaces;

import domain.proposalTemplate.Document;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for managing show proposal templates.
 * Provides operations to query and retrieve document templates used for show proposals.
 */
public interface ShowProposalTemplateRepository {
    /**
     * Retrieves all document templates sorted by name in ascending order.
     *
     * @return list of all document templates
     */
    List<Document> findAllOrderByNameAsc();

    /**
     * Retrieves all document templates for a specific language, sorted by name.
     *
     * @param language the language to filter by
     * @return list of document templates in the specified language
     */
    List<Document> findByLanguageOrderByNameAsc(String language);

    /**
     * Finds a document template by its name.
     *
     * @param name the name of the template
     * @return Optional containing the document if found, empty otherwise
     */
    Optional<Document> findByName(String name);
}
