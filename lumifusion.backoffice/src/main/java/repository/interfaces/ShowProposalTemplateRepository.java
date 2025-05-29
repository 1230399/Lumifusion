package repository.interfaces;

import domain.proposalTemplate.Document;
import domain.proposalTemplate.TemplateStatus;

import java.util.List;
import java.util.Optional;

public interface ShowProposalTemplateRepository {
    List<Document> findByStatusOrderByNameAsc(TemplateStatus status);

    List<Document> findByLanguageAndStatusOrderByNameAsc(String language, TemplateStatus status);

    Optional<Document> findByNameAndStatus(String name, TemplateStatus status);
}
