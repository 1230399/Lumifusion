package domain.showProposal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.net.MalformedURLException;

import static org.junit.jupiter.api.Assertions.*;

class VideoTest {

    @Test
    void ensureDefaultConstructorCreatesEmptyVideo() {
        Video video = new Video();
        assertNull(video.getUrl());
    }

    @Test
    void ensureValidHttpUrlCreatesVideoSuccessfully() {
        String validUrl = "http://example.com";
        Video video = new Video(validUrl);
        assertEquals(validUrl, video.getUrl());
    }

    @Test
    void ensureValidHttpsUrlCreatesVideoSuccessfully() {
        String validUrl = "https://www.youtube.com/watch?v=123";
        Video video = new Video(validUrl);
        assertEquals(validUrl, video.getUrl());
    }

    @Test
    void ensureValidDomainFormatCreatesVideoSuccessfully() {
        String validDomain = "youtube.com/watch?v=123";
        Video video = new Video(validDomain);
        assertEquals(validDomain, video.getUrl());
    }

    @Test
    void ensureUrlWithWhitespaceIsTrimmed() {
        String urlWithSpaces = "  https://example.com  ";
        Video video = new Video(urlWithSpaces);
        assertEquals("https://example.com", video.getUrl());
    }

    @Test
    void ensureNullUrlThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Video(null)
        );
        assertEquals("Video URL cannot be null or empty", exception.getMessage());
    }

    @Test
    void ensureEmptyUrlThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Video("")
        );
        assertEquals("Video URL cannot be null or empty", exception.getMessage());
    }

    @Test
    void ensureWhitespaceOnlyUrlThrowsException() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Video("   ")
        );
        assertEquals("Video URL cannot be null or empty", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "http://invalid space.com",
            "https://invalid[].com"
    })
    void ensureMalformedHttpUrlsThrowException(String invalidUrl) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Video(invalidUrl)
        );
        assertTrue(exception.getMessage().startsWith("Invalid URL format:"));
        assertInstanceOf(MalformedURLException.class, exception.getCause());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "nodot",
            "onlydot.",
            ".startswithdo",
            "has space.com",
            "double..dot.com",
            "empty..com",
            ".com",
            "domain.",
            "a.",
            ".b"
    })
    void ensureInvalidDomainFormatsThrowException(String invalidDomain) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new Video(invalidDomain)
        );
        assertTrue(exception.getMessage().startsWith("Invalid URL format:"));
        assertNull(exception.getCause());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "https://www.youtube.com/watch?v=123",
            "http://example.com",
            "https://subdomain.example.com/path/to/video",
            "youtube.com/watch",
            "www.example.com",
            "subdomain.example.com/path",
            "example.co.uk",
            "a.b.c.d.com"
    })
    void ensureValidUrlFormatsAreAccepted(String validUrl) {
        assertDoesNotThrow(() -> new Video(validUrl));
        Video video = new Video(validUrl);
        assertEquals(validUrl, video.getUrl());
    }

    @Test
    void ensureVideosWithSameUrlAreEqual() {
        String url = "https://example.com";
        Video video1 = new Video(url);
        Video video2 = new Video(url);

        assertTrue(video1.equals(video2));
        assertTrue(video2.equals(video1));
        assertEquals(video1.hashCode(), video2.hashCode());
    }

    @Test
    void ensureVideosWithDifferentUrlsAreNotEqual() {
        Video video1 = new Video("https://example.com");
        Video video2 = new Video("https://different.com");

        assertFalse(video1.equals(video2));
        assertFalse(video2.equals(video1));
        assertNotEquals(video1.hashCode(), video2.hashCode());
    }

    @Test
    void ensureVideoEqualsItself() {
        Video video = new Video("https://example.com");
        assertTrue(video.equals(video));
    }

    @Test
    void ensureVideoDoesNotEqualNull() {
        Video video = new Video("https://example.com");
        assertFalse(video.equals(null));
    }

    @Test
    void ensureVideoDoesNotEqualDifferentClass() {
        Video video = new Video("https://example.com");
        String notAVideo = "https://example.com";
        assertFalse(video.equals(notAVideo));
    }

    @Test
    void ensureDefaultConstructedVideosAreEqual() {
        Video video1 = new Video();
        Video video2 = new Video();

        assertTrue(video1.equals(video2));
        assertEquals(video1.hashCode(), video2.hashCode());
    }

    @Test
    void ensureDefaultVideoDoesNotEqualVideoWithUrl() {
        Video defaultVideo = new Video();
        Video urlVideo = new Video("https://example.com");

        assertFalse(defaultVideo.equals(urlVideo));
        assertFalse(urlVideo.equals(defaultVideo));
    }

    @Test
    void ensureToStringReturnsUrl() {
        String url = "https://example.com";
        Video video = new Video(url);
        assertEquals(url, video.toString());
    }

    @Test
    void ensureToStringHandlesNullUrl() {
        Video video = new Video();
        assertNull(video.toString());
    }

    @Test
    void ensureVeryLongValidUrlIsAccepted() {
        String longUrl = "https://www.verylongdomainname.com/very/long/path/to/video/with/many/segments/and/parameters?param1=value1&param2=value2&param3=value3";
        assertDoesNotThrow(() -> new Video(longUrl));
        Video video = new Video(longUrl);
        assertEquals(longUrl, video.getUrl());
    }

    @Test
    void ensureMinimumValidDomainIsAccepted() {
        String minDomain = "a.b";
        assertDoesNotThrow(() -> new Video(minDomain));
        Video video = new Video(minDomain);
        assertEquals(minDomain, video.getUrl());
    }

    @Test
    void ensureUrlWithNumbersAndHyphensIsAccepted() {
        String complexUrl = "https://sub-domain123.example-site.co.uk/path-123/video_456";
        assertDoesNotThrow(() -> new Video(complexUrl));
        Video video = new Video(complexUrl);
        assertEquals(complexUrl, video.getUrl());
    }

    @Test
    void ensureCaseSensitivityIsPreserved() {
        String upperCaseUrl = "HTTPS://EXAMPLE.COM";
        String lowerCaseUrl = "https://example.com";

        Video upperVideo = new Video(upperCaseUrl);
        Video lowerVideo = new Video(lowerCaseUrl);

        assertEquals(upperCaseUrl, upperVideo.getUrl());
        assertEquals(lowerCaseUrl, lowerVideo.getUrl());
        assertNotEquals(upperVideo, lowerVideo);
    }
}