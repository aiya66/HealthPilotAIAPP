CREATE CONSTRAINT food_name IF NOT EXISTS
FOR (n:Food) REQUIRE n.name IS UNIQUE;

CREATE CONSTRAINT disease_name IF NOT EXISTS
FOR (n:Disease) REQUIRE n.name IS UNIQUE;

CREATE CONSTRAINT nutrient_name IF NOT EXISTS
FOR (n:Nutrient) REQUIRE n.name IS UNIQUE;

MERGE (food:Food {name: "燕麦"})
MERGE (nutrient:Nutrient {name: "膳食纤维"})
MERGE (disease:Disease {name: "高血压"})
MERGE (food)-[:RICH_IN]->(nutrient)
MERGE (disease)-[:AVOID]->(food);

MERGE (food1:Food {name: "三文鱼"})
MERGE (food2:Food {name: "香蕉"})
MERGE (food3:Food {name: "西兰花"})
MERGE (food4:Food {name: "全麦面包"})
MERGE (nutrient1:Nutrient {name: "Omega-3"})
MERGE (nutrient2:Nutrient {name: "钾"})
MERGE (nutrient3:Nutrient {name: "维生素C"})
MERGE (nutrient4:Nutrient {name: "蛋白质"})
MERGE (disease1:Disease {name: "糖尿病"})
MERGE (disease2:Disease {name: "高脂血症"})
MERGE (goal1:HealthGoal {name: "控糖"})
MERGE (goal2:HealthGoal {name: "改善睡眠"})
MERGE (food1)-[:RICH_IN]->(nutrient1)
MERGE (food2)-[:RICH_IN]->(nutrient2)
MERGE (food3)-[:RICH_IN]->(nutrient3)
MERGE (food1)-[:RICH_IN]->(nutrient4)
MERGE (food4)-[:RICH_IN]->(nutrient4)
MERGE (disease1)-[:AVOID]->(food4)
MERGE (disease2)-[:AVOID]->(food1)
MERGE (goal1)-[:RECOMMEND]->(food3)
MERGE (goal1)-[:RECOMMEND]->(food2)
MERGE (goal2)-[:RECOMMEND]->(food1);
