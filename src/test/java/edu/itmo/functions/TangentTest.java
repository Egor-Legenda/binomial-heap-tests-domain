package edu.itmo.functions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Тестирование функции тангенса")
public class TangentTest {

    @ParameterizedTest
    @CsvSource({
            "0.0, 0.0", // x=0
            "0.7853981633974483, 1.0", // x=pi/4
            "0.5235987755982988, 0.5773502691896257", // x=pi/6
            "-1.0471975511965976, -1.7320508075688772", // x=-pi/3
            "7.068583470577034, 1.0", // x=2*pi + pi/4
            "-6.806784082777885, -0.5773502691896257", // x=-2*pi - pi /3
            "3.6651914291881, 0.5773502691896257", // x=7pi/6
            "-3.6651914291881, -0.5773502691896257", // x=-7pi/6
            "1, 1.557407724654897"

    })
    void testCalculationTangentWithValidNumbers(double input, double expected) {
        // arrange
        // act
        var tanX = Tangent.tan(input);
        // assert
        assertEquals(expected, tanX, 1e-10);
    }

    @ParameterizedTest
    @CsvSource({
            "1.5707963267948966", // x=pi/2
            "-1.5707963267948966", // x=-pi/2
    })
    void testCalculationTangentUndefinedPointsReturnNaN(double input) {
        // arrange
        // act
        var tanX = Tangent.tan(input);
        // assert
        assertTrue(Double.isNaN(tanX));
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN})
    void testCalculationTangentNaNInputReturnNaN(double input) {
        // arrange
        // act
        var tanX = Tangent.tan(input);
        // assert
        assertTrue(Double.isNaN(tanX));
    }


}
