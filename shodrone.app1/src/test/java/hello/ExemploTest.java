package hello;

import org.junit.Test;

import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.Assert.assertThat;

/**
 * A comment
 */
public class ExemploTest {


    @Test
    public void greeterSaysHello() {
        assertThat("", containsString(""));
    }

}
