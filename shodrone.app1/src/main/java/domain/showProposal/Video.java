package domain.showProposal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Value object representing a video associated with a show proposal.
 */
@Embeddable
public class Video {
    @Column(name = "video_url")
    private String url;


    public Video() {
    }

    public Video(String url) {
        validate(url);
    }

    public void validate(String url) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalArgumentException("Video URL cannot be null or empty");
        }

        String modifiedUrl = url;

        if (!modifiedUrl.contains("www.")) {
            modifiedUrl = "www." + modifiedUrl;
        }

        if (!modifiedUrl.endsWith(".com") && !modifiedUrl.endsWith(".pt")) {
            modifiedUrl = modifiedUrl + ".com";
        }

        this.url = modifiedUrl;
    }



    public String getUrl() {
        return url;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Video video)) return false;
        return url.equals(video.url);
    }
}