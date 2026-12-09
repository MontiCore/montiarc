/* (c) https://github.com/MontiCore/monticore */
package montiarc._cocos;

import arcprepost._ast.ASTArcPrePost;
import arcprepost._cocos.ArcPrePostASTArcPrePostCoCo;
import com.google.common.base.Preconditions;
import montiarc.MontiArcMill;
import org.codehaus.commons.nullanalysis.NotNull;

/** Prevents preconditions from reading values that only exist after the reaction. */
public class ArcPrePostPreConditionDoesNotReferenceOutputPorts
  implements ArcPrePostASTArcPrePostCoCo {

  @Override
  public void check(@NotNull ASTArcPrePost arcPrePost) {
    Preconditions.checkNotNull(arcPrePost);
    if (!arcPrePost.isPresentPre()) {
      return;
    }

    var traverser = MontiArcMill.inheritanceTraverser();
    traverser.add4ExpressionsBasis(new NoOutputPortInPreConditionVisitor());
    arcPrePost.getPre().accept(traverser);
  }
}
