/* (c) https://github.com/MontiCore/monticore */
package prepost;

component OutputPortInPrecondition {
  port out int result;
  pre: result > 0;
  post: true;
}
