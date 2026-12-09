/* (c) https://github.com/MontiCore/monticore */
package montiarc._cocos;

import arcprepost._ast.ASTArcPrePost;
import arcprepost._cocos.ArcPrePostASTArcPrePostCoCo;
import de.monticore.ocl.oclexpressions._ast.ASTOCLExpressionsNode;
import de.monticore.ocl.oclexpressions._visitor.OCLExpressionsVisitor2;
import de.se_rwth.commons.logging.Log;

import static montiarc.util.PrePostError.OCL_EXPRESSION_OUTSIDE_ARC_PRE_POST;

/** Restricts expressions introduced through OCLExpressions to ArcPrePost conditions. */
public class ArcPrePostOCLExpressionsAreScoped
    implements ArcPrePostASTArcPrePostCoCo, OCLExpressionsVisitor2 {

  private int arcPrePostDepth;
  private int forbiddenDepth;

  static void registerWith(MontiArcCoCoChecker checker) {
    ArcPrePostOCLExpressionsAreScoped rule = new ArcPrePostOCLExpressionsAreScoped();
    checker.addCoCo(rule);
    checker.getTraverser().add4OCLExpressions(rule);
  }

  @Override
  public void check(ASTArcPrePost node) {
    arcPrePostDepth++;
  }

  @Override
  public void endVisit(ASTArcPrePost node) {
    arcPrePostDepth--;
  }

  @Override
  public void visit(ASTOCLExpressionsNode node) {
    // Report only the outermost forbidden OCL expression.
    if (arcPrePostDepth == 0 && forbiddenDepth++ == 0) {
      Log.error(OCL_EXPRESSION_OUTSIDE_ARC_PRE_POST.format(),
        node.get_SourcePositionStart(), node.get_SourcePositionEnd());
    }
  }

  @Override
  public void endVisit(ASTOCLExpressionsNode node) {
    if (arcPrePostDepth == 0) {
      forbiddenDepth--;
    }
  }
}
