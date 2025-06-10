package domainDTO.mapper;

import domain.proposalTemplate.Document;
import domainDTO.DocumentDTO;

import java.util.ArrayList;
import java.util.List;

public class ShowProposalTemplateMapper {
    public static DocumentDTO toDTO(Document proposalTemplate) {
        return new DocumentDTO(proposalTemplate);
    }

    public static List<DocumentDTO> toDTOList(List<Document> activeTemplates) {
        List<DocumentDTO> documentDTOList = new ArrayList<>();
        for (Document template : activeTemplates) {
            documentDTOList.add(toDTO(template));
        }
        return documentDTOList;
    }
}
