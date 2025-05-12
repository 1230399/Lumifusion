package services;

import domain.catalogue.*;
import domain.costumer.Customer;
import domainDTO.FigureDTO;
import domainDTO.mapper.FigureMapper;
import repository.interfaces.FigureRepository;

import java.text.Normalizer;
import java.util.*;
import java.util.stream.Collectors;

public class FigureService {
    private final FigureRepository figureRepository;
    private final FigureMapper figureMapper;

    public FigureService(FigureRepository figureRepository, FigureMapper figureMapper) {
        this.figureRepository = figureRepository;
        this.figureMapper = figureMapper;
    }

    public FigureDTO createFigure(FigureDTO figureDTO, Customer customer) {
        Figure figure = figureMapper.toEntity(figureDTO, customer);
        Figure savedFigure = figureRepository.save(figure);
        return figureMapper.toDTO(savedFigure);
    }

    public FigureDTO updateFigure(String catalogCode, FigureDTO figureDTO, Customer customer) {
        Figure existingFigure = figureRepository.findByCatalogCode(catalogCode)
                .orElseThrow(() -> new IllegalArgumentException("Figure not found: " + catalogCode));

        figureMapper.updateEntityFromDTO(existingFigure, figureDTO, customer);
        Figure updated = figureRepository.save(existingFigure);
        return figureMapper.toDTO(updated);
    }

    public FigureDTO getFigureByCatalogCode(String catalogCode, String userId) {
        return figureRepository.findByCatalogCode(catalogCode)
                .filter(figure -> figure.canAccess(userId))
                .map(figureMapper::toDTO)
                .orElseThrow(() -> new IllegalArgumentException("No access or not found: " + catalogCode));
    }

    public List<FigureDTO> getFiguresForUser(String userId) {
        return figureRepository.findAll().stream()
                .filter(figure -> figure.canAccess(userId))
                .map(figureMapper::toDTO)
                .collect(Collectors.toList());
    }

    public List<FigureDTO> searchByCategory(List<String> categories, String userId) {
        Set<FigureDTO> result = new HashSet<>();
        for (String cat : categories) {
            try {
                FigureStyle style = FigureStyle.valueOf(cat.toUpperCase());
                result.addAll(
                        figureRepository.findByStyle(style).stream()
                                .filter(figure -> figure.canAccess(userId))
                                .map(figureMapper::toDTO)
                                .collect(Collectors.toSet())
                );
            } catch (IllegalArgumentException e) {
                // Skip unknown categories
            }
        }
        return new ArrayList<>(result);
    }

    public List<FigureDTO> searchByKeyword(String keyword, String userId) {
        String normalized = normalize(keyword);
        return figureRepository.findAll().stream()
                .filter(figure -> figure.canAccess(userId))
                .filter(f -> normalize(f.getDescription().getText()).contains(normalized))
                .map(figureMapper::toDTO)
                .collect(Collectors.toList());
    }

    public void grantAccess(String catalogCode, Set<String> userIds) {
        Figure figure = figureRepository.findByCatalogCode(catalogCode)
                .orElseThrow(() -> new IllegalArgumentException("Figure not found"));

        Set<String> current = new HashSet<>(figure.getAuthorizedUsers());
        current.addAll(userIds);
        figure.setAuthorizedUsers(current);
        figureRepository.save(figure);
    }

    public void revokeAccess(String catalogCode, String userId) {
        Figure figure = figureRepository.findByCatalogCode(catalogCode)
                .orElseThrow(() -> new IllegalArgumentException("Figure not found"));

        Set<String> current = new HashSet<>(figure.getAuthorizedUsers());
        current.remove(userId);
        figure.setAuthorizedUsers(current);
        figureRepository.save(figure);
    }

    public void deleteFigure(String catalogCode) {
        if (!figureRepository.existsByCatalogCode(catalogCode)) {
            throw new IllegalArgumentException("Figure not found: " + catalogCode);
        }
        figureRepository.deleteByCatalogCode(catalogCode);
    }

    private String normalize(String input) {
        return Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("[^\\p{ASCII}]", "")
                .toLowerCase();
    }
}
