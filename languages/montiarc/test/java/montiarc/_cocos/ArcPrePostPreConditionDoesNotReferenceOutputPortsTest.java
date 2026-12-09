/* (c) https://github.com/MontiCore/monticore */
package montiarc._cocos;

import com.google.common.base.Preconditions;
import de.se_rwth.commons.logging.Log;
import montiarc.MontiArcTestBase;
import montiarc._ast.ASTMACompilationUnit;
import montiarc.util.Error;
import org.codehaus.commons.nullanalysis.NotNull;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static montiarc.util.PrePostError.OUTGOING_PORT_IN_PRECONDITION;
import static org.assertj.core.api.Assertions.assertThat;

/** The class under test is {@link ArcPrePostPreConditionDoesNotReferenceOutputPorts}. */
class ArcPrePostPreConditionDoesNotReferenceOutputPortsTest extends MontiArcTestBase {

  @ParameterizedTest
  @ValueSource(strings = {
    // Inputs and component fields describe the state before the reaction.
    """
      component ValidInputAndField {
        port in int input;
        port out int result;
        int limit = 0;
        pre: input >= limit;
        post: result >= 0;
      }
    """,
    // An output is available in the postcondition.
    """
      component ValidOutputInPostcondition {
        port out int result;
        post: result >= 0;
      }
    """,
    // A local OCL variable that shadows an output is not a port reference.
    """
      component ValidShadowingVariable {
        port out int result;
        pre: let int result = 1 in result > 0;
        post: true;
      }
    """
  })
  void shouldAcceptPreconditionsWithoutOutputPortReferences(@NotNull String model) {
    Preconditions.checkNotNull(model);
    ASTMACompilationUnit ast = compile(model);
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();
    checker.addCoCo(new ArcPrePostPreConditionDoesNotReferenceOutputPorts());

    checker.checkAll(ast);

    assertThat(Log.getFindings()).isEmpty();
  }

  @ParameterizedTest
  @MethodSource("preconditionsWithOutputPortReferences")
  void shouldRejectOutputPortReferencesInPreconditions(@NotNull String model,
                                                       @NotNull Error... errors) {
    Preconditions.checkNotNull(model);
    Preconditions.checkNotNull(errors);
    ASTMACompilationUnit ast = compile(model);
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();
    checker.addCoCo(new ArcPrePostPreConditionDoesNotReferenceOutputPorts());

    checker.checkAll(ast);

    assertThat(getLoggedErrorCodes()).containsExactlyInAnyOrder(getErrorCodes(errors));
  }

  private static Stream<Arguments> preconditionsWithOutputPortReferences() {
    return Stream.of(
      arg("""
          component InvalidDirectReference {
            port out int result;
            pre: result > 0;
            post: true;
          }
          """,
        OUTGOING_PORT_IN_PRECONDITION
      ),
      arg("""
          component InvalidNestedReference {
            port out int result;
            pre: if true then result > 0 else true;
            post: true;
          }
          """,
        OUTGOING_PORT_IN_PRECONDITION
      ),
      arg("""
          component InvalidMultipleReferences {
            port out int first;
            port out int second;
            pre: first > second;
            post: true;
          }
          """,
        OUTGOING_PORT_IN_PRECONDITION,
        OUTGOING_PORT_IN_PRECONDITION
      )
    );
  }
}
