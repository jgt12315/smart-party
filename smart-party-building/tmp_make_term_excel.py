from pathlib import Path

from openpyxl import Workbook


file_path = Path.home() / "AppData" / "Local" / "Temp" / "student_portrait_term_test.xlsx"
workbook = Workbook()
sheet = workbook.active
sheet.title = "学生画像"
sheet.append(["学号", "姓名", "学期", "绩点", "志愿时长", "入党材料评分", "党团活动评分", "奖惩情况"])
sheet.append(["user", "测试学生", "2025-2026-1", 3.52, 62, 84, 80, 90])
sheet.append(["user", "测试学生", "2025-2026-2", 3.88, 86, 92, 91, 95])
sheet.append(["admin", "管理员样例", "2025-2026-1", 3.44, 50, 78, 76, 88])
workbook.save(file_path)
print(file_path)
