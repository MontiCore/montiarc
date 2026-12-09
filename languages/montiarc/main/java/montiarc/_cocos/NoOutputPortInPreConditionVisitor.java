/* (c) https://github.com/MontiCore/monticore */
package montiarc._cocos;

import arcbasis._symboltable.IArcBasisScope;
import com.google.common.base.Preconditions;
import de.monticore.expressions.expressionsbasis._ast.ASTNameExpression;
import de.monticore.expressions.expressionsbasis._visitor.ExpressionsBasisVisitor2;
import de.monticore.symbols.compsymbols._symboltable.Port2VariableAdapter;
import de.se_rwth.commons.logging.Log;
import org.codehaus.commons.nullanalysis.NotNull;

import static montiarc.util.PrePostError.OUTGOING_PORT_IN_PRECONDITION;

/** Reports references to output ports in a precondition. */
public class NoOutputPortInPreConditionVisitor implements ExpressionsBasisVisitor2 {

  @Override
  public void visit(@NotNull ASTNameExpression expression) {
    Preconditions.checkNotNull(expression);
    Preconditions.checkState(expression.getEnclosingScope() instanceof IArcBasisScope);
    IArcBasisScope scope = (IArcBasisScope) expression.getEnclosingScope();
    var variables = scope.resolveVariableMany(expression.getName());

    // Unknown and ambiguous names are diagnosed by symbol resolution and type checking.
    if (variables.size() == 1 && variables.get(0) instanceof Port2VariableAdapter adapter
        && adapter.getAdaptee().isOutgoing()) {
      Log.error(OUTGOING_PORT_IN_PRECONDITION.format(expression.getName()),
        expression.get_SourcePositionStart(), expression.get_SourcePositionEnd());
    }
  }
}
