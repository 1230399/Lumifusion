package hello;

import org.junit.Test;

import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.Assert.assertThat;

/**
 * A comment
 */
public class ExemploTest {

    private Exemplo greeter = new Exemplo("g");

    @Test
    public void greeterSaysHello() {
        assertThat(greeter.getNome(), containsString("g"));
    }

}
