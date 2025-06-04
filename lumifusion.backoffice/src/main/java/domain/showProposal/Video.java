package domain.showProposal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Objects;

/**
 * Value object representing a video associated with a show proposal.
 */
@Embeddable
public class Video {
    @Column
    private String videoPath;

    public Video() {
    }

    public Video(String videoPath) {
        validate(videoPath);
        //url = url.trim();
        this.videoPath = videoPath.trim();
    }

    private void validate(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("Video URL cannot be null or empty");
        }

        String trimmedUrl = url.trim();

        // Check if it's a valid URL with protocol
        if (trimmedUrl.startsWith("http://") || trimmedUrl.startsWith("https://")) {
            try {
                new URL(trimmedUrl);
                return;
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Invalid URL format: " + url, e);
            }
        }

        // Check if it's a valid domain/path format without protocol
        if (isValidDomainFormat(trimmedUrl)) {
            return;
        }

        throw new IllegalArgumentException("Invalid URL format: " + url);
    }

    private boolean isValidDomainFormat(String url) {
        // Basic validation for domain format
        // Must contain at least one dot and have valid characters
        if (!url.contains(".")) {
            return false;
        }

        // Check for invalid characters (basic validation)
        if (url.contains(" ") || url.startsWith(".") || url.endsWith(".")) {
            return false;
        }

        // Must have at least domain.extension format
        String[] parts = url.split("\\.");
        if (parts.length < 2) {
            return false;
        }

        // Check that domain parts are not empty
        for (String part : parts) {
            if (part.trim().isEmpty()) {
                return false;
            }
        }

        return true;
    }

    public String getVideoPath() {
        return videoPath;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Video video)) return false;
        return Objects.equals(videoPath, video.videoPath);
    }

    @Override
    public int hashCode() {
        return Objects.hash(videoPath);
    }

    @Override
    public String toString() {
        return videoPath;
    }
}