package domainDTO.mapper;

import domain.proposalTemplate.Document;
import domainDTO.DocumentDTO;

import java.util.ArrayList;
import java.util.List;

public class ShowProposalTemplateMapper {
    public static DocumentDTO toDTO(Document proposalTemplate) {
        return new DocumentDTO(proposalTemplate);
    }

    /**
     * Converts a list of Document objects to a list of DocumentDTO objects.
     *
     * @param activeTemplates The list of Document objects to be converted
     * @return A list of DocumentDTO objects mapped from the input documents
     */
    public static List<DocumentDTO> toDTOList(List<Document> activeTemplates) {
        List<DocumentDTO> documentDTOList = new ArrayList<>();
        for (Document template : activeTemplates) {
            documentDTOList.add(toDTO(template));
        }
        return documentDTOList;
    }
}
