/* (c) https://github.com/MontiCore/monticore */
package montiarc._cocos;

import arcbasis._cocos.NoSideEffectInContextVisitor;
import arcprepost._ast.ASTArcPrePost;
import arcprepost._cocos.ArcPrePostASTArcPrePostCoCo;
import montiarc.MontiArcMill;

/**
 * Rejects explicit updates in ArcPrePost conditions. As in other expression contexts,
 * calls are permitted and their purity is assumed.
 */
public class ArcPrePostConditionsAreSideEffectFree implements ArcPrePostASTArcPrePostCoCo {

  @Override
  public void check(ASTArcPrePost arcPrePost) {
    var traverser = MontiArcMill.inheritanceTraverser();
    traverser.add4AssignmentExpressions(new NoSideEffectInContextVisitor("ArcPrePost conditions"));
    if (arcPrePost.isPresentPre()) {
      arcPrePost.getPre().accept(traverser);
    }
    arcPrePost.getPost().accept(traverser);
  }
}
