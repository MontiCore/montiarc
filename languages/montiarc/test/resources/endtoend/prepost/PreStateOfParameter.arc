/* (c) https://github.com/MontiCore/monticore */
package prepost;

component PreStateOfParameter(int limit) {
  post: limit == limit@pre;
}
