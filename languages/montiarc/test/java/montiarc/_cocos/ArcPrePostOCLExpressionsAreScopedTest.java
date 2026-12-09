/* (c) https://github.com/MontiCore/monticore */
package montiarc._cocos;

import com.google.common.base.Preconditions;
import de.se_rwth.commons.logging.Log;
import montiarc.MontiArcMill;
import montiarc.MontiArcTestBase;
import montiarc._ast.ASTMACompilationUnit;
import org.codehaus.commons.nullanalysis.NotNull;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;

import static montiarc.util.PrePostError.OCL_EXPRESSION_OUTSIDE_ARC_PRE_POST;
import static org.assertj.core.api.Assertions.assertThat;

/** The class under test is {@link ArcPrePostOCLExpressionsAreScoped}. */
class ArcPrePostOCLExpressionsAreScopedTest extends MontiArcTestBase {

  @ParameterizedTest
  @ValueSource(strings = {
    """
      component ValidImplication {
        pre: true implies true;
        post: if true then true else false;
      }
    """,
    """
      import java.util.List;
      component ValidQuantifiers {
        List<int> values = [1, 2, 3];
        pre: forall int x in values: x > 0;
        post: exists int x in values: x == 2;
      }
    """,
    """
      component ValidSetExpression {
        pre: 1 isin {1, 2, 3};
        post: {1, 2} union {3} == {1, 2, 3};
      }
    """,
    """
      component ValidAdvancedOCLExpressions {
        java.lang.Object selected = "value";
        post: (any {1, 2, 3}) > 0
          && (iterate {
            value in {1, 2, 3};
            int result = 0 : result = result + value
          }) > 0
          && (typeif selected instanceof String then true else false);
      }
    """,
    """
      component ValidOCLKeywordsAsIdentifiers {
        int typeif = 1;
        int instanceof = 2;
        int then = 3;
        int else = 4;
        int if = 5;
        int implies = 6;
        int forall = 7;
        int exists = 8;
        int any = 9;
        int let = 10;
        int in = 11;
        int iterate = 12;
        post: true;
      }
    """,
  })
  void shouldAcceptOCLExpressionsInArcPrePost(@NotNull String model) {
    Preconditions.checkNotNull(model);
    ASTMACompilationUnit ast = parse(model);
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();
    ArcPrePostOCLExpressionsAreScoped.registerWith(checker);

    checker.checkAll(ast);

    assertThat(Log.getFindings()).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(strings = {
    "boolean value = true implies false;",
    "boolean value = (true implies false) implies (false implies true);",
    "int value = if true then 1 else 0;",
    "List<int> values = [1, 2, 3]; "
      + "boolean value = forall int x in values: x > 0;",
    "int value = any {1, 2, 3};",
    "int value = iterate { element in {1, 2, 3}; "
      + "int result = 0 : result = result + element };",
    "java.lang.Object selected = \"value\"; "
      + "String value = typeif selected instanceof String then selected else \"\";",
  })
  void shouldRejectOCLExpressionsOutsideArcPrePost(@NotNull String field) {
    Preconditions.checkNotNull(field);
    ASTMACompilationUnit ast = parse(
      "import java.util.List; component Invalid { " + field + " post: true; }");
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();
    ArcPrePostOCLExpressionsAreScoped.registerWith(checker);

    checker.checkAll(ast);

    assertThat(getLoggedErrorCodes())
      .containsExactly(OCL_EXPRESSION_OUTSIDE_ARC_PRE_POST.getErrorCode());
  }

  @Test
  void shouldReportSeparateViolationsOnBothSidesOfArcPrePost() {
    ASTMACompilationUnit ast = parse("""
      component Invalid {
        boolean before = true implies false;
        pre: true implies true;
        post: true implies true;
        boolean after = false implies true;
      }
      """);
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();
    ArcPrePostOCLExpressionsAreScoped.registerWith(checker);

    checker.checkAll(ast);

    assertThat(getLoggedErrorCodes()).containsExactly(
      OCL_EXPRESSION_OUTSIDE_ARC_PRE_POST.getErrorCode(),
      OCL_EXPRESSION_OUTSIDE_ARC_PRE_POST.getErrorCode());
  }

  @ParameterizedTest
  @ValueSource(strings = {
    "List<int> values = [];",
    "List<int> values = [1, 2, 3];",
    "boolean value = 1 isin {1, 2, 3};",
  })
  void shouldAcceptExistingCollectionExpressionsOutsideArcPrePost(@NotNull String field) {
    Preconditions.checkNotNull(field);
    ASTMACompilationUnit ast = parse(
      "import java.util.List; component Valid { " + field + " post: true; }");
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();
    ArcPrePostOCLExpressionsAreScoped.registerWith(checker);

    checker.checkAll(ast);

    assertThat(Log.getFindings()).isEmpty();
  }

  private ASTMACompilationUnit parse(@NotNull String model) {
    try {
      return MontiArcMill.parser().parse_StringMACompilationUnit(model).orElseThrow();
    } catch (IOException e) {
      throw new IllegalStateException(e);
    }
  }
}
