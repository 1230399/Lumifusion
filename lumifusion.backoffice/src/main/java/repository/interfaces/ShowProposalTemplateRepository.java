package repository.interfaces;

import domain.proposalTemplate.Document;

import java.util.List;
import java.util.Optional;

public interface ShowProposalTemplateRepository {
    List<Document> findAllOrderByNameAsc();

    List<Document> findByLanguageOrderByNameAsc(String language);

    Optional<Document> findByName(String name);
}
