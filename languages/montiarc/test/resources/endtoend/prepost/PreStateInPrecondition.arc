/* (c) https://github.com/MontiCore/monticore */
package prepost;

component PreStateInPrecondition {
  int stored = 1;
  pre: stored@pre > 0;
  post: true;
}
