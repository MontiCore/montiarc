/* (c) https://github.com/MontiCore/monticore */
package montiarc._cocos;

import arcprepost._ast.ASTArcPrePost;
import arcprepost._cocos.ArcPrePostASTArcPrePostCoCo;
import de.monticore.expressions.expressionsbasis._ast.ASTExpression;
import de.monticore.expressions.expressionsbasis._ast.ASTNameExpression;
import de.monticore.expressions.expressionsbasis._visitor.ExpressionsBasisVisitor2;
import de.monticore.ocl.oclexpressions._ast.ASTOCLAtPreQualification;
import de.monticore.ocl.oclexpressions._visitor.OCLExpressionsVisitor2;
import de.monticore.symbols.basicsymbols._symboltable.IBasicSymbolsScope;
import de.monticore.symbols.compsymbols._symboltable.ComponentTypeSymbol;
import de.monticore.types3.SymTypeRelations;
import de.monticore.types3.TypeCheck3;
import de.se_rwth.commons.logging.Log;

import static montiarc.util.PrePostError.PRE_STATE_OPERAND_UNSUPPORTED;
import static montiarc.util.PrePostError.PRE_STATE_OUTSIDE_POSTCONDITION;

/** Limits pre-state reads to mutable scalar component fields. */
public class ArcPrePostPreStateIsSupported
    implements ArcPrePostASTArcPrePostCoCo, ExpressionsBasisVisitor2, OCLExpressionsVisitor2 {

  private ASTArcPrePost currentContract;
  private boolean inPostcondition;

  static void registerWith(MontiArcCoCoChecker checker) {
    var rule = new ArcPrePostPreStateIsSupported();
    checker.addCoCo(rule);
    checker.getTraverser().add4ExpressionsBasis(rule);
    checker.getTraverser().add4OCLExpressions(rule);
  }

  @Override
  public void check(ASTArcPrePost node) {
    currentContract = node;
  }

  @Override
  public void endVisit(ASTArcPrePost node) {
    currentContract = null;
  }

  @Override
  public void visit(ASTExpression node) {
    if (isPostconditionRoot(node)) {
      inPostcondition = true;
    }
  }

  @Override
  public void endVisit(ASTExpression node) {
    if (isPostconditionRoot(node)) {
      inPostcondition = false;
    }
  }

  private boolean isPostconditionRoot(ASTExpression node) {
    return currentContract != null && currentContract.getPost() == node;
  }

  @Override
  public void visit(ASTOCLAtPreQualification qualification) {
    if (inPostcondition || isPostconditionRoot(qualification)) {
      checkOperand(currentContract, qualification);
    } else {
      Log.error(PRE_STATE_OUTSIDE_POSTCONDITION.format(),
        qualification.get_SourcePositionStart(), qualification.get_SourcePositionEnd());
    }
  }

  private void checkOperand(ASTArcPrePost arcPrePost, ASTOCLAtPreQualification qualification) {
    var operand = qualification.getExpression();
    if (!(operand instanceof ASTNameExpression name)) {
      Log.error(PRE_STATE_OPERAND_UNSUPPORTED.format(),
        qualification.get_SourcePositionStart(), qualification.get_SourcePositionEnd());
      return;
    }
    var type = TypeCheck3.typeOf(operand);
    if (type.isObscureType()) {
      return;
    }
    if ((!type.isPrimitive() && !SymTypeRelations.isString(type))
        || !isMutableComponentField(arcPrePost, name)) {
      Log.error(PRE_STATE_OPERAND_UNSUPPORTED.format(),
        qualification.get_SourcePositionStart(), qualification.get_SourcePositionEnd());
    }
  }

  private boolean isMutableComponentField(ASTArcPrePost arcPrePost, ASTNameExpression name) {
    var ports = arcPrePost.getEnclosingScope().resolvePortMany(name.getName());
    if (!ports.isEmpty()) {
      return false;
    }
    if (!arcPrePost.getEnclosingScope().isPresentSpanningSymbol()
        || !(arcPrePost.getEnclosingScope().getSpanningSymbol() instanceof ComponentTypeSymbol component)
        || !(name.getEnclosingScope() instanceof IBasicSymbolsScope scope)) {
      return false;
    }
    return scope.resolveVariable(name.getName()).stream()
      .anyMatch(variable -> component.getFields().stream().anyMatch(field -> field == variable));
  }
}
