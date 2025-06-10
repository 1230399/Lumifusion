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

    /**
     * Validates the given video URL string.
     * <p>
     * The URL is considered valid if:
     * <ul>
     *   <li>It is not {@code null} or empty.</li>
     *   <li>It starts with "http://" or "https://" and is a well-formed URL.</li>
     *   <li>It matches a valid domain/path format without protocol (as determined by {@code isValidDomainFormat}).</li>
     * </ul>
     * If the URL is invalid, an {@link IllegalArgumentException} is thrown with a descriptive message.
     *
     * @param url the video URL to validate
     * @throws IllegalArgumentException if the URL is {@code null}, empty, or does not match the expected formats
     */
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

    /**
     * Validates whether the given URL string is in a basic domain format.
     * <p>
     * The validation checks that:
     * <ul>
     *   <li>The URL contains at least one dot ('.').</li>
     *   <li>The URL does not contain spaces, does not start or end with a dot.</li>
     *   <li>The URL has at least a "domain.extension" format (at least two parts separated by a dot).</li>
     *   <li>None of the domain parts are empty or consist only of whitespace.</li>
     * </ul>
     *
     * @param url the URL string to validate
     * @return {@code true} if the URL is in a valid domain format, {@code false} otherwise
     */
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