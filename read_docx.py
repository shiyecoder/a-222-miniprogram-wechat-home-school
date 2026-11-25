import win32com.client
import os

def read_docx_to_txt(doc_file):
    """读取docx文件并保存为txt"""
    abs_path = os.path.abspath(doc_file)
    
    if not os.path.exists(abs_path):
        print(f"文件不存在: {abs_path}")
        return
    
    print(f"\n{'='*50}")
    print(f"正在处理: {doc_file}")
    print(f"{'='*50}")
    
    # 使用Word COM接口打开文档
    word = win32com.client.Dispatch("Word.Application")
    word.Visible = False  # 不显示Word窗口
    
    try:
        doc = word.Documents.Open(abs_path)
        
        # 提取所有段落文本
        paragraphs_text = []
        for para in doc.Paragraphs:
            text = para.Range.Text.strip()
            if text:
                paragraphs_text.append(text)
        
        # 显示文档基本信息
        print(f"文档段落数: {len(paragraphs_text)}")
        
        # 提取与系统功能相关的段落
        function_keywords = ['功能', '模块', '需求', '管理员', '教师', '家长', '学生', 
                           '用户', '微信', '小程序', '家校', '管理系统', '登录', '注册',
                           '消息', '通知', '作业', '成绩', '课程', '班级', '学校']
        
        print("\n=== 与系统功能相关的重要段落 ===")
        count = 0
        for i, text in enumerate(paragraphs_text):
            if any(keyword in text for keyword in function_keywords):
                if len(text) > 30:  # 过滤太短的段落
                    print(f"段落 {i+1}: {text[:300]}...")
                    count += 1
                    if count >= 10:  # 只显示前10个相关段落
                        print("... (更多内容请查看txt文件)")
                        break
        
        # 提取完整文本并保存到txt文件
        full_text = doc.Content.Text
        
        # 生成输出文件名
        output_file = doc_file.replace('.docx', '.txt')
        if output_file == doc_file:
            output_file = doc_file + '.txt'
        
        with open(output_file, 'w', encoding='utf-8') as f:
            f.write(full_text)
        
        print(f"\n=== 完整文档内容已保存到: {output_file} ===")
        print(f"文档总长度: {len(full_text)} 字符")
        
        # 关闭文档
        doc.Close()
        
    except Exception as e:
        print(f"处理文件时出错: {e}")
    finally:
        # 关闭Word应用
        try:
            word.Quit()
        except:
            pass


if __name__ == "__main__":
    # 要处理的文件列表
    doc_files = [
        '毕设构思.docx',
        '基于微信小程序开发的家校社高校学生管理系统.docx'
    ]
    
    for doc_file in doc_files:
        read_docx_to_txt(doc_file)
    
    print("\n" + "="*50)
    print("所有文件处理完成！")
    print("="*50)









