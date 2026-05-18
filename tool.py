import os

filename = "80MB_test.txt"
target_size = 80 * 1024 * 1024  

with open(filename, "w", encoding="utf-8") as f:
    current_size = 0
    line_num = 1
    while current_size < target_size:
        # 每次写入一行带有行号的文本
        line = f"这是第 {line_num} 行测试数据，用于填充至6MB大小。人工智能帮助您生成所需文件。\n"
        f.write(line)
        # 获取当前文件大小
        current_size = os.path.getsize(filename)
        line_num += 1

print(f"文件已生成: {filename}，大小: {current_size / 1024 / 1024:.2f} MB")
