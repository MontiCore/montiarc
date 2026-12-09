/* (c) https://github.com/MontiCore/monticore */
package montiarc._cocos;

import arcautomaton._cocos.EventTriggerExists;
import arcautomaton._cocos.NoInputPortInEntryAction;
import arcautomaton._cocos.NoInputPortInExitAction;
import arcautomaton._cocos.NoNonSyncInputPortInDoAction;
import arcautomaton._cocos.NoNonSyncInputPortInEpsilonTransition;
import arcautomaton._cocos.NoOtherInputPortInMsgTransition;
import arcautomaton._cocos.NoStatechartAnteAction;
import arcbasis._cocos.ArcBasisASTArcComponentTypeCoCo;
import arcbasis._cocos.AtomicMaxOneBehavior;
import arcbasis._cocos.AtomicNoConnector;
import arcbasis._cocos.BehaviorInDecomposed;
import arcbasis._cocos.CheckNoFieldDependencyCycles;
import arcbasis._cocos.CircularInheritance;
import arcbasis._cocos.CompArgSideEffectFree;
import arcbasis._cocos.ComponentNameCapitalization;
import arcbasis._cocos.ConfigurationParameterAssignment;
import arcbasis._cocos.ConnectorDirectionsFit;
import arcbasis._cocos.ConnectorPortsExist;
import arcbasis._cocos.ConnectorTimingsFit;
import arcbasis._cocos.ConnectorTypesFit;
import arcbasis._cocos.FeedbackStrongCausality;
import arcbasis._cocos.FieldInitTypeFits;
import arcbasis._cocos.FieldNameCapitalization;
import arcbasis._cocos.NoComponentReferenceCycle;
import arcbasis._cocos.NoFieldInDefaultParameterValue;
import arcbasis._cocos.NoFieldInSubcomponentArgument;
import arcbasis._cocos.NoFieldInSuperComponentArgument;
import arcbasis._cocos.NoParameterDefaultForwardReference;
import arcbasis._cocos.NoPortInDefaultParameterValue;
import arcbasis._cocos.NoPortInFieldDeclaration;
import arcbasis._cocos.NoPortInSubcomponentArgument;
import arcbasis._cocos.NoPortInSuperComponentArgument;
import arcbasis._cocos.OnlyAssignmentOrCallExpressionStatement;
import arcbasis._cocos.OptionalConfigurationParametersLast;
import arcbasis._cocos.OracleStereotypeValueExists;
import arcbasis._cocos.ParameterDefaultValueSideEffectFree;
import arcbasis._cocos.ParameterDefaultValueTypeFits;
import arcbasis._cocos.ParameterNameCapitalization;
import arcbasis._cocos.PortHeritageTimingFits;
import arcbasis._cocos.PortHeritageTypeFits;
import arcbasis._cocos.PortNameCapitalization;
import arcbasis._cocos.PortUniqueSender;
import arcbasis._cocos.PortsConnected;
import arcbasis._cocos.QualifiedComponentTypeRawType;
import arcbasis._cocos.RefinementPortsMatch;
import arcbasis._cocos.SubPortsConnected;
import arcbasis._cocos.SubcomponentNameCapitalization;
import arcbasis._cocos.TypeBound;
import arcbasis._cocos.TypeParameterCapitalization;
import arcbasis.context.WithinComponentResolver;
import arccompute._cocos.MaxOneInit;
import arccompute._cocos.NoInitWithoutCompute;
import arccompute._cocos.NoInputPortsInInitialCompute;
import arccompute._cocos.NoNonSyncInputPortInCompute;
import arcprepost._cocos.PrePostIsBoolean;
import arcprepost._cocos.TriggerPortExists;
import com.google.common.base.Preconditions;
import comfortablearc._cocos.AtomicNoAutoConnect;
import comfortablearc._cocos.MaxOneAutoConnect;
import de.monticore.expressions.assignmentexpressions._cocos.AssignmentExpressionsASTAssignmentExpressionCoCo;
import de.monticore.expressions.assignmentexpressions.cocos.AssignmentExpressionsOnlyAssignToLValuesCoCo;
import de.monticore.scbasis._cocos.AnteBlockOnlyWithInitialStateModifier;
import de.monticore.scbasis._cocos.AtLeastOneInitialState;
import de.monticore.scbasis._cocos.MaxOneInitialState;
import de.monticore.scbasis._cocos.TransitionSourceTargetExists;
import de.monticore.scbasis._cocos.UniqueStates;
import de.monticore.scstatehierarchy.NoSubstatesHandler;
import de.monticore.sctransitions4code._cocos.TransitionPreconditionsAreBoolean;
import de.monticore.statements.mccommonstatements.cocos.ExpressionStatementIsValid;
import de.monticore.statements.mccommonstatements.cocos.ForConditionHasBooleanType;
import de.monticore.statements.mccommonstatements.cocos.IfConditionHasBooleanType;
import de.monticore.types.mcbasictypes.cocos.QualifiedTypeHasNoTypeParameters;
import de.monticore.statements.mccommonstatements.cocos.SwitchCaseTypesValid;
import de.monticore.statements.mcvardeclarationstatements._cocos.VarDeclarationInitializationHasCorrectType;
import de.monticore.statements.mcvardeclarationstatements._cocos.VarDeclarationNameAlreadyDefinedInScope;
import modes._cocos.MaxOneModeAutomaton;
import modes._cocos.ModeAutomatonContainsNoStates;
import modes._cocos.ModeOmitPortDefinition;
import modes._cocos.NoCodeBlockInModeTransitions;
import modes._cocos.StatechartContainsNoMode;
import montiarc.MontiArcMill;
import montiarc._visitor.MontiArcTraverser;
import org.codehaus.commons.nullanalysis.NotNull;
import variablearc._cocos.AtomicMaxOneBehavior4Family;
import variablearc._cocos.AtomicNoConnector4Family;
import variablearc._cocos.BehaviorInDecomposed4Family;
import variablearc._cocos.CheckNoFieldDependencyCycles4Family;
import variablearc._cocos.CircularInheritance4Family;
import variablearc._cocos.ConfigurationParameterAssignment4Family;
import variablearc._cocos.ConnectorDirectionsFit4Family;
import variablearc._cocos.ConnectorPortsExist4Family;
import variablearc._cocos.ConnectorTimingsFit4Family;
import variablearc._cocos.ConnectorTypesFit4Family;
import variablearc._cocos.ConstraintIsBoolean;
import variablearc._cocos.ConstraintSatisfied4Comp;
import variablearc._cocos.ConstraintSideEffectFree;
import variablearc._cocos.EventTriggerExists4Family;
import variablearc._cocos.ExpressionStatementIsValid4Family;
import variablearc._cocos.FeatureNameCapitalization;
import variablearc._cocos.FeatureSelectable;
import variablearc._cocos.FeatureUsage;
import variablearc._cocos.FeedbackStrongCausality4Family;
import variablearc._cocos.FieldInitTypeFits4Family;
import variablearc._cocos.ForConditionHasBooleanType4Family;
import variablearc._cocos.IfConditionHasBooleanType4Family;
import variablearc._cocos.MaxOneInit4Family;
import variablearc._cocos.NoComponentReferenceCycle4Family;
import variablearc._cocos.NoFieldInConstraint;
import variablearc._cocos.NoFieldInDefaultParameterValue4Family;
import variablearc._cocos.NoFieldInSubcomponentArgument4Family;
import variablearc._cocos.NoFieldInSuperComponentArgument4Family;
import variablearc._cocos.NoFieldInVarIfCondition;
import variablearc._cocos.NoInitWithoutCompute4Family;
import variablearc._cocos.NoInputPortInEntryAction4Family;
import variablearc._cocos.NoInputPortInExitAction4Family;
import variablearc._cocos.NoInputPortsInInitialCompute4Family;
import variablearc._cocos.NoNonSyncInputPortInCompute4Family;
import variablearc._cocos.NoNonSyncInputPortInDoAction4Family;
import variablearc._cocos.NoNonSyncInputPortInEpsilonTransition4Family;
import variablearc._cocos.NoOtherInputPortInMsgTransition4Family;
import variablearc._cocos.NoPortInConstraint;
import variablearc._cocos.NoPortInDefaultParameterValue4Family;
import variablearc._cocos.NoPortInFieldDeclaration4Family;
import variablearc._cocos.NoPortInSubcomponentArgument4Family;
import variablearc._cocos.NoPortInSuperComponentArgument4Family;
import variablearc._cocos.NoPortInVarIfCondition;
import variablearc._cocos.PortHeritageTimingFits4Family;
import variablearc._cocos.PortHeritageTypeFits4Family;
import variablearc._cocos.PortUniqueSender4Family;
import variablearc._cocos.PortsConnected4Family;
import variablearc._cocos.SubPortsConnected4Family;
import variablearc._cocos.SubcomponentConstraintsImplied;
import variablearc._cocos.SubcomponentsConstraint;
import variablearc._cocos.SwitchCaseTypesValid4Family;
import variablearc._cocos.TransitionPreconditionsAreBoolean4Family;
import variablearc._cocos.TypeBound4Family;
import variablearc._cocos.UniqueIdentifier4Family;
import variablearc._cocos.VarDeclarationInitializationHasCorrectType4Family;
import variablearc._cocos.VarDeclarationNameAlreadyDefinedInScope4Family;
import variablearc._cocos.VarIfIsBoolean;
import variablearc._cocos.VarIfSideEffectFree;
import variablearc._cocos.VariableArcASTArcVarIfCoCo;
import variablearc._cocos.VariationPointPresent;
import variablearc._cocos.arcbasis.UniqueIdentifier;
import variablearc.causality.CausalityResolver;
import variablearc.check.TypeCheck4Family;
import variablearc.presence.PresenceResolver;

/**
 * Bundle of CoCos for the MontiArc language.
 */
public class MontiArcCoCos {

  public static MontiArcCoCoChecker afterParser() {
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();

    checker.addCoCo(new CompArgSideEffectFree());
    checker.addCoCo(new ParameterDefaultValueSideEffectFree());
    checker.addCoCo(new ConstraintSideEffectFree());
    checker.addCoCo(new VarIfSideEffectFree());
    checker.addCoCo(new ArcPrePostConditionsAreSideEffectFree());
    ArcPrePostOCLExpressionsAreScoped.registerWith(checker);

    return checker;
  }

  public static MontiArcCoCoChecker afterSymTab(@NotNull WithinComponentResolver withinComponentResolver,
                                                 @NotNull PresenceResolver presenceResolver) {
    return afterSymTab(false, withinComponentResolver, presenceResolver);
  }

  public static MontiArcCoCoChecker afterSymTab(boolean novar,
                                                 @NotNull WithinComponentResolver withinComponentResolver,
                                                 @NotNull PresenceResolver presenceResolver) {
    Preconditions.checkNotNull(withinComponentResolver);
    Preconditions.checkNotNull(presenceResolver);
    TypeCheck4Family typeCheck = new TypeCheck4Family(withinComponentResolver, presenceResolver);
    MontiArcCoCoChecker checker = new MontiArcCoCoChecker();
    MontiArcTraverser traverser;

    if (novar) {
      checker.addCoCo((VariableArcASTArcVarIfCoCo) new UnsupportedVariability());
    }

    // ArcBasis CoCos
    if (!novar) {
      checker.addCoCo(new CircularInheritance4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new PortsConnected4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new PortUniqueSender4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new SubPortsConnected4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new ConnectorPortsExist4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new ConnectorTypesFit4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new ConnectorDirectionsFit4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new ConnectorTimingsFit4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new AtomicNoConnector4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new AtomicMaxOneBehavior4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new FeedbackStrongCausality4Family(withinComponentResolver, presenceResolver,
        new CausalityResolver(withinComponentResolver, presenceResolver)));
    } else {
      checker.addCoCo(new CircularInheritance());
      checker.addCoCo(new PortsConnected());
      checker.addCoCo(new PortUniqueSender());
      checker.addCoCo(new SubPortsConnected());
      checker.addCoCo(new ConnectorPortsExist());
      checker.addCoCo(new ConnectorTypesFit());
      checker.addCoCo(new ConnectorDirectionsFit());
      checker.addCoCo(new ConnectorTimingsFit());
      checker.addCoCo(new AtomicNoConnector());
      checker.addCoCo(new AtomicMaxOneBehavior());
      checker.addCoCo(new FeedbackStrongCausality());
    }
    checker.addCoCo(new OptionalConfigurationParametersLast());
    checker.addCoCo(new NoParameterDefaultForwardReference());
    if (!novar) {
      checker.addCoCo(new NoComponentReferenceCycle4Family(presenceResolver));
    } else {
      checker.addCoCo(new NoComponentReferenceCycle());
    }
    if (!novar) {
      checker.addCoCo(new PortHeritageTimingFits4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new PortHeritageTypeFits4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo((ArcBasisASTArcComponentTypeCoCo) new ConfigurationParameterAssignment4Family(withinComponentResolver, presenceResolver));
    } else {
      checker.addCoCo(new PortHeritageTimingFits());
      checker.addCoCo(new PortHeritageTypeFits());
      checker.addCoCo((ArcBasisASTArcComponentTypeCoCo) new ConfigurationParameterAssignment());
    }
    if (!novar) {
      checker.addCoCo(new FieldInitTypeFits4Family(typeCheck));
    } else {
      checker.addCoCo(new FieldInitTypeFits());
    }
    checker.addCoCo(new ParameterDefaultValueTypeFits());
    checker.addCoCo((ArcBasisASTArcComponentTypeCoCo) new OracleStereotypeValueExists());
    if (!novar) {
      checker.addCoCo(new NoFieldInDefaultParameterValue4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoFieldInSuperComponentArgument4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoPortInDefaultParameterValue4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoPortInFieldDeclaration4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoFieldInSubcomponentArgument4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoPortInSubcomponentArgument4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoPortInSuperComponentArgument4Family(withinComponentResolver, presenceResolver));
    } else {
      checker.addCoCo(new NoFieldInSuperComponentArgument());
      checker.addCoCo(new NoFieldInDefaultParameterValue());
      checker.addCoCo(new NoFieldInSubcomponentArgument());
      checker.addCoCo(new NoPortInDefaultParameterValue());
      checker.addCoCo(new NoPortInFieldDeclaration());
      checker.addCoCo(new NoPortInSubcomponentArgument());
      checker.addCoCo(new NoPortInSuperComponentArgument());
    }
    checker.addCoCo(new ComponentNameCapitalization());
    checker.addCoCo(new SubcomponentNameCapitalization());
    checker.addCoCo(new PortNameCapitalization());
    checker.addCoCo(new FieldNameCapitalization());
    checker.addCoCo(new ParameterNameCapitalization());
    if (!novar) {
      checker.addCoCo(new UniqueIdentifier4Family(withinComponentResolver, presenceResolver));
    } else {
      checker.addCoCo(new UniqueIdentifier());
    }
    checker.addCoCo(new RefinementPortsMatch());
    if (!novar) {
      checker.addCoCo(new CheckNoFieldDependencyCycles4Family(presenceResolver));
    } else {
      checker.addCoCo(new CheckNoFieldDependencyCycles());
    }
    if (!novar) {
      checker.addCoCo(new VarDeclarationNameAlreadyDefinedInScope4Family(withinComponentResolver, presenceResolver));
    } else {
      checker.addCoCo(new VarDeclarationNameAlreadyDefinedInScope());
    }
    if (!novar) {
      checker.addCoCo(new BehaviorInDecomposed4Family(withinComponentResolver, presenceResolver));
    } else {
      checker.addCoCo(new BehaviorInDecomposed());
    }
    checker.addCoCo(new OnlyAssignmentOrCallExpressionStatement());
    checker.addCoCo(new BreakStatementTargetsLoop());

    // ArcBasis Generics CoCos
    checker.addCoCo(new TypeParameterCapitalization());
    checker.addCoCo(new QualifiedComponentTypeRawType());
    checker.addCoCo(new QualifiedTypeHasNoTypeParameters());

    // VariableArc
    checker.addCoCo(new NoFieldInConstraint());
    checker.addCoCo(new ConstraintIsBoolean());
    checker.addCoCo(new FeatureNameCapitalization());
    checker.addCoCo(new FeatureUsage());
    checker.addCoCo(new NoPortInConstraint());
    if (!novar) {
      checker.addCoCo(new ConstraintSatisfied4Comp(presenceResolver));
      SubcomponentConstraintsImplied subcomponentConstraintsImplied =
        new SubcomponentConstraintsImplied(withinComponentResolver, presenceResolver);
      checker.addCoCo(subcomponentConstraintsImplied);
      checker.addCoCo(new SubcomponentsConstraint(withinComponentResolver, presenceResolver, subcomponentConstraintsImplied));
      checker.addCoCo(new FeatureSelectable(presenceResolver));
      checker.addCoCo(new VariationPointPresent(presenceResolver));
      checker.addCoCo(new NoFieldInVarIfCondition());
      checker.addCoCo(new NoPortInVarIfCondition());
      checker.addCoCo(new VarIfIsBoolean());
    }

    // Modes
    checker.addCoCo(new MaxOneModeAutomaton());
    checker.addCoCo(new ModeAutomatonContainsNoStates());
    checker.addCoCo(new NoCodeBlockInModeTransitions());
    //checker.addCoCo(new ModeAutomataInDecomposedComponent());
    checker.addCoCo(new ModeOmitPortDefinition());
    checker.addCoCo(new StatechartContainsNoMode());

    // SCBasis, SCActions, and SCTransitions4Code CoCos
    checker.addCoCo(new UniqueStates(MontiArcMill.inheritanceTraverser()));
    checker.addCoCo(new TransitionSourceTargetExists());
    if (!novar) {
      checker.addCoCo(new TransitionPreconditionsAreBoolean4Family(typeCheck));
    } else {
      checker.addCoCo(new TransitionPreconditionsAreBoolean());
    }
    traverser = MontiArcMill.inheritanceTraverser();
    traverser.setSCStateHierarchyHandler(new NoSubstatesHandler());
    checker.addCoCo(new AtLeastOneInitialState(traverser));
    checker.addCoCo(new AnteBlockOnlyWithInitialStateModifier());

    // ArcAutomaton CoCos
    if (!novar) {
      checker.addCoCo(new EventTriggerExists4Family(withinComponentResolver, presenceResolver));
    } else {
      checker.addCoCo(new EventTriggerExists());
    }
    checker.addCoCo(new NoStatechartAnteAction());
    traverser = MontiArcMill.inheritanceTraverser();
    traverser.setSCStateHierarchyHandler(new NoSubstatesHandler());
    checker.addCoCo(new MaxOneInitialState(traverser));
    if (!novar) {
      checker.addCoCo(new NoInputPortInEntryAction4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoInputPortInExitAction4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoNonSyncInputPortInDoAction4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoNonSyncInputPortInEpsilonTransition4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoOtherInputPortInMsgTransition4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new PortReadWriteInDoAction4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new PortReadWriteInTransition4Family(withinComponentResolver, presenceResolver));
    } else {
      checker.addCoCo(new NoInputPortInEntryAction());
      checker.addCoCo(new NoInputPortInExitAction());
      checker.addCoCo(new NoNonSyncInputPortInDoAction());
      checker.addCoCo(new NoNonSyncInputPortInEpsilonTransition());
      checker.addCoCo(new NoOtherInputPortInMsgTransition());
      checker.addCoCo(new PortReadWriteInDoAction4MontiArc());
      checker.addCoCo(new PortReadWriteInTransition4MontiArc());
    }
    // ArcAutomaton CoCos adapted for MontiArc

    // Unit CoCos
    checker.addCoCo(new MaUnitTestConfiguredCorrectly());

    // ArcCompute CoCos
    if (!novar) {
      checker.addCoCo(new NoInputPortsInInitialCompute4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoNonSyncInputPortInCompute4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new PortReadWriteInCompute4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new NoInitWithoutCompute4Family(withinComponentResolver, presenceResolver));
      checker.addCoCo(new MaxOneInit4Family(withinComponentResolver, presenceResolver));
    } else {
      checker.addCoCo(new NoInputPortsInInitialCompute());
      checker.addCoCo(new NoNonSyncInputPortInCompute());
      checker.addCoCo(new PortReadWriteInCompute4MontiArc());
      checker.addCoCo(new NoInitWithoutCompute());
      checker.addCoCo(new MaxOneInit());
    }

    // MontiArc CoCos
    if (!novar) {
      checker.addCoCo((ArcBasisASTArcComponentTypeCoCo) new TypeBound4Family(withinComponentResolver, presenceResolver));
    } else {
      checker.addCoCo((ArcBasisASTArcComponentTypeCoCo) new TypeBound());
    }
    checker.addCoCo(new RootNoInstance());
    checker.addCoCo(new ImportedSymbolExists());

    // ComfortableArc Cocos
    if (!novar) {
      checker.addCoCo(new MaxOneAutoConnect4Family(presenceResolver));
      checker.addCoCo(new AtomicNoAutoConnect4Family(presenceResolver));
    } else {
      checker.addCoCo(new MaxOneAutoConnect());
      checker.addCoCo(new AtomicNoAutoConnect());
    }

    // Basic MontiCore cocos
    checker.addCoCo((AssignmentExpressionsASTAssignmentExpressionCoCo) new AssignmentExpressionsOnlyAssignToLValuesCoCo());
    if (!novar) {
      checker.addCoCo(new ExpressionStatementIsValid4Family(typeCheck));
      checker.addCoCo(new VarDeclarationInitializationHasCorrectType4Family(typeCheck));
      checker.addCoCo(new ForConditionHasBooleanType4Family(typeCheck));
      checker.addCoCo(new ForEachIsValid4Family(typeCheck));
      checker.addCoCo(new IfConditionHasBooleanType4Family(typeCheck));
      checker.addCoCo(new SwitchCaseTypesValid4Family(typeCheck));
    } else {
      checker.addCoCo(new ExpressionStatementIsValid());
      checker.addCoCo(new VarDeclarationInitializationHasCorrectType());
      checker.addCoCo(new ForConditionHasBooleanType());
      checker.addCoCo(new ForEachIsValid4MA());
      checker.addCoCo(new IfConditionHasBooleanType());
      checker.addCoCo(new SwitchCaseTypesValid());
    }

    // Block unsupported model elements
    checker.addCoCo(new UnsupportedAutomatonElements.FinalStates());

    // PrePost
    if (!novar) {
      checker.addCoCo(new PrePostIsBoolean4Family(typeCheck));
      checker.addCoCo(new TriggerPortExists4Family(withinComponentResolver, presenceResolver));
    } else {
      checker.addCoCo(new PrePostIsBoolean());
      checker.addCoCo(new TriggerPortExists());
    }
    ArcPrePostPreStateIsSupported.registerWith(checker);
    checker.addCoCo(new ArcPrePostPreConditionDoesNotReferenceOutputPorts());

    return checker;
  }
}
