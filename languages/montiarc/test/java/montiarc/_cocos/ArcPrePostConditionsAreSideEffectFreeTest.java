/* (c) https://github.com/MontiCore/monticore */
package montiarc._cocos;

import montiarc.MontiArcTestBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static montiarc.util.ArcError.NON_PURE_EXPRESSION;
import static org.assertj.core.api.Assertions.assertThat;

class ArcPrePostConditionsAreSideEffectFreeTest extends MontiArcTestBase {

  @ParameterizedTest
  @ValueSource(strings = {
    "pre: (counter = 1) == 1; post: true;",
    "post: counter++ == 0;"
  })
  void shouldRejectUpdatesInArcPrePostConditions(String arcPrePost) {
    var ast = compile("component C { int counter = 0; " + arcPrePost + " }");
    var checker = new MontiArcCoCoChecker();
    checker.addCoCo(new ArcPrePostConditionsAreSideEffectFree());

    checker.checkAll(ast);

    assertThat(getLoggedErrorCodes()).containsExactly(NON_PURE_EXPRESSION.getErrorCode());
  }
}
