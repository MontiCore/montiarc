/* (c) https://github.com/MontiCore/monticore */
package prepost;

component SideEffectInArcPrePost {
  int counter = 0;
  post: counter++ == 0;
}
