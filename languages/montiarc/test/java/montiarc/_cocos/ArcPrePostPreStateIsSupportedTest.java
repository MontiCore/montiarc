/* (c) https://github.com/MontiCore/monticore */
package montiarc._cocos;

import com.google.common.base.Preconditions;
import de.monticore.class2mc.OOClass2MCResolver;
import de.se_rwth.commons.logging.Log;
import montiarc.MontiArcMill;
import montiarc.MontiArcTestBase;
import montiarc._ast.ASTMACompilationUnit;
import montiarc.util.Error;
import org.codehaus.commons.nullanalysis.NotNull;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static montiarc.util.PrePostError.PRE_STATE_OPERAND_UNSUPPORTED;
import static montiarc.util.PrePostError.PRE_STATE_OUTSIDE_POSTCONDITION;
import static org.assertj.core.api.Assertions.assertThat;

/** The class under test is {@link ArcPrePostPreStateIsSupported}. */
class ArcPrePostPreStateIsSupportedTest extends MontiArcTestBase {

  @BeforeEach
  void initJavaTypes() {
    MontiArcMill.globalScope().addAdaptedTypeSymbolResolver(new OOClass2MCResolver());
    MontiArcMill.globalScope().addAdaptedOOTypeSymbolResolver(new OOClass2MCResolver());
  }

  @ParameterizedTest
  @ValueSource(strings = {
    // A primitive component field is part of the pre-state.
    """
      component ValidField {
        int stored = 1;
        post: stored >= stored@pre;
      }
    """,
    // Other primitive kinds use the same snapshot mechanism.
    """
      component ValidBooleanField {
        boolean enabled = true;
        post: enabled@pre;
      }
    """,
    """
      component ValidFloatingPointField {
        double measurement = 1.5;
        post: measurement >= measurement@pre;
      }
    """,
    """
      component ValidCharacterField {
        char marker = 'a';
        post: marker == marker@pre;
      }
    """,
    // Strings are immutable and can therefore be captured safely.
    """
      component ValidStringField {
        String storedText = "initial";
        post: storedText == storedText@pre;
      }
    """,
  })
  void shouldAcceptSupportedPreStateReads(@NotNull String model) {
    Preconditions.checkNotNull(model);
    ASTMACompilationUnit ast = compile(model);
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();
    ArcPrePostPreStateIsSupported.registerWith(checker);

    checker.checkAll(ast);

    assertThat(Log.getFindings()).isEmpty();
  }

  @Test
  void shouldNotReportUnsupportedOperandForObscureType() {
    ASTMACompilationUnit ast = compile("component C { post: unknown == unknown@pre; }");
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();
    ArcPrePostPreStateIsSupported.registerWith(checker);

    checker.checkAll(ast);

    assertThat(getLoggedErrorCodes())
      .doesNotContain(PRE_STATE_OPERAND_UNSUPPORTED.getErrorCode());
  }

  @ParameterizedTest
  @MethodSource("unsupportedPreStateReads")
  void shouldRejectUnsupportedPreStateReads(@NotNull String model,
                                            @NotNull Error... errors) {
    Preconditions.checkNotNull(model);
    Preconditions.checkNotNull(errors);
    ASTMACompilationUnit ast = compile(model);
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();
    ArcPrePostPreStateIsSupported.registerWith(checker);

    checker.checkAll(ast);

    assertThat(getLoggedErrorCodes())
      .containsExactlyInAnyOrder(getErrorCodes(errors));
  }

  private static Stream<Arguments> unsupportedPreStateReads() {
    return Stream.of(
      arg("""
          component MixedPreStateContexts {
            int stored = 1;
            pre: stored@pre > 0;
            post: stored >= stored@pre;
            int outside = stored@pre;
            post: stored@pre > 0;
          }
          """,
        PRE_STATE_OUTSIDE_POSTCONDITION,
        PRE_STATE_OUTSIDE_POSTCONDITION
      ),
      // @pre has no meaning in a precondition.
      arg("""
          component InvalidPrecondition {
            int stored = 1;
            pre: stored@pre > 0;
            post: true;
          }
          """,
        PRE_STATE_OUTSIDE_POSTCONDITION
      ),
      // An event input without a trigger is not tied to the monitored reaction.
      arg("""
          component InvalidUntriggeredInput {
            port in int input;
            post: input == input@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      // A synchronous input is stable during its tick, so @pre would be redundant.
      arg("""
          component InvalidSynchronousInput {
            port sync in int input;
            post: input == input@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      // A triggering event input is stable during its reaction as well.
      arg("""
          component InvalidTriggeringInput {
            port in int input;
            trigger: input;
            post: input == input@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      // Component parameters never change, so their pre-state adds no information.
      arg("""
          component InvalidParameter(int limit) {
            post: limit == limit@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      // A different event input is unavailable for a reaction triggered by 'first'.
      arg("""
          component InvalidNonTriggeringInput {
            port in int first;
            port in int second;
            trigger: first;
            post: second == second@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      // Outputs belong to the post-state and are not valid snapshot sources.
      arg("""
          component InvalidOutput {
            port out int result;
            post: result == result@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      // Mutable collection values are deliberately outside the supported snapshot profile.
      arg("""
          import java.util.List;
          component InvalidCollectionField {
            List<int> values = [1, 2];
            post: values == values@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      // Boxed primitives are objects and are not covered by the primitive-or-String profile.
      arg("""
          component InvalidBoxedField {
            java.lang.Integer stored = 1;
            post: stored == stored@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      // Only a direct field read has an unambiguous snapshot source.
      arg("""
          component InvalidComputedOperand {
            int stored = 1;
            post: stored == (stored + 1)@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      // Constants have no changing component state to snapshot.
      arg("""
          component InvalidIntegerLiteral {
            post: 1 == 1@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      arg("""
          component InvalidStringLiteral {
            post: "a" == "a"@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      ),
      // A nested qualification is not a direct component-field read.
      arg("""
          component InvalidNestedPreState {
            int stored = 1;
            post: stored == stored@pre@pre;
          }
          """,
        PRE_STATE_OPERAND_UNSUPPORTED
      )
    );
  }
}
