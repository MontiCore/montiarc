/* (c) https://github.com/MontiCore/monticore */
package prepost;

component AdvancedOCLExpressionsOutsideArcPrePost {
  int selected = any {1, 2, 3};
  int sum = iterate {
    value in {1, 2, 3};
    int result = 0 : result = result + value
  };
  java.lang.Object candidate = "value";
  String typed = typeif candidate instanceof String then candidate else "";
  post: true;
}
