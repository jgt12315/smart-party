import os
# Use a Linux-friendly path, or relative path
os.environ['HF_HOME'] = '/app/model_cache'
os.environ['HF_ENDPOINT'] = 'https://hf-mirror.com'
os.environ['HF_HUB_DISABLE_SYMLINKS_WARNING'] = '1'

import pymysql
from sentence_transformers import SentenceTransformer, util
from db import get_conn


model = SentenceTransformer("paraphrase-multilingual-MiniLM-L12-v2", device="cpu")
def load_kb():
    conn = get_conn()
    cur = conn.cursor(pymysql.cursors.DictCursor)
    cur.execute("SELECT * FROM knowledge_base")
    data = cur.fetchall()
    conn.close()
    return data

KB = load_kb()
# Flatten questions including similar questions
FLAT_QUESTIONS = []
FLAT_MAPPING = []

for row in KB:
    # Add main question
    if row.get('question'):
        FLAT_QUESTIONS.append(row['question'])
        FLAT_MAPPING.append(row)
    
    # Add similar questions
    if row.get('similar_questions'):
        aliases = row['similar_questions'].split('|')
        for alias in aliases:
            alias = alias.strip()
            if alias:
                FLAT_QUESTIONS.append(alias)
                FLAT_MAPPING.append(row)

EMB = model.encode(FLAT_QUESTIONS, normalize_embeddings=True)


def search(q,top_k=5):
    """
       搜索相似问题，返回多个结果

       参数：
           q: 用户问题
           top_k: 返回最相似的前k个结果（默认5个）

       返回：
           (results, scores) - 结果列表和分数列表
       """
    if not model or EMB is None:  # 【新增】检查模型是否加载
        return [], []  # 修改：返回两个空列表

    try:
        # 编码问题
        q_emb = model.encode(q, normalize_embeddings=True)

        # 计算相似度
        scores = util.cos_sim(q_emb, EMB)[0]

        # 获取top_k个最相似的结果
        top_indices = scores.argsort(descending=True)[:top_k]

        results = []
        result_scores = []
        seen_ids = set()

        for idx in top_indices:
            score = float(scores[idx])
            matched_row = FLAT_MAPPING[int(idx)]
            row_id = matched_row['id']

            if score > 0.3 and row_id not in seen_ids:  # 只保留分数>0.3的结果
                results.append(matched_row)
                result_scores.append(score)
                seen_ids.add(row_id)

        print(f"搜索: '{q}' -> 找到 {len(results)} 个相关结果")  # 打印调试信息
        return results, result_scores  # 修改：返回两个列表

    except Exception as e:
        print(f"搜索出错: {e}")
        return [], []  # 修改：返回两个空列表