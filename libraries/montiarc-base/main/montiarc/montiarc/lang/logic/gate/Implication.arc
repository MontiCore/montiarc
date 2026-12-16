/* (c) https://github.com/MontiCore/monticore */
package montiarc.lang.logic.gate;

/**
 * This component computes the logical implication of two boolean inputs.
 * It outputs true if the antecedent a is false or the consequent b is true.
 */
component Implication {

  port sync in boolean a;
  port sync in boolean b;
  port sync out boolean q;

  compute {
    q = (!a)||b;
  }
}
