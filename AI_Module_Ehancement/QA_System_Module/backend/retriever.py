import os

os.environ['HF_HOME'] = 'D:/party_building_ai/model_cache'
os.environ['HF_ENDPOINT'] = 'https://hf-mirror.com'
os.environ['HF_HUB_DISABLE_SYMLINKS_WARNING'] = '1'

import pymysql
import numpy as np
from sentence_transformers import SentenceTransformer, util
from db import get_conn

# 1. 加载模型
model = SentenceTransformer("paraphrase-multilingual-MiniLM-L12-v2", device="cpu")


def load_kb():
    conn = get_conn()
    cur = conn.cursor(pymysql.cursors.DictCursor)
    cur.execute("SELECT id, question, answer, similar_questions, category, source, tags FROM knowledge_base")
    data = cur.fetchall()
    conn.close()
    return data


KB_DATA = load_kb()  # 原始数据库行


# FLAT_QUESTIONS 存所有的问法（包括原问题和所有相似问题）
# FLAT_MAPPING 存对应的原始数据行，保持索引一一对应
FLAT_QUESTIONS = []
FLAT_MAPPING = []

for row in KB_DATA:
    # A. 加入主问题
    if row['question']:
        FLAT_QUESTIONS.append(row['question'])
        FLAT_MAPPING.append(row)

    # B. 加入多种问法（别名）
    if row.get('similar_questions'):
        # 用 "|" 分隔
        aliases = row['similar_questions'].split('|')
        for alias in aliases:
            alias = alias.strip()
            if alias:
                FLAT_QUESTIONS.append(alias)
                FLAT_MAPPING.append(row)  # 关键：映射到同一行数据

print(f"✅ 知识库加载完成：共 {len(KB_DATA)} 条知识，生成了 {len(FLAT_QUESTIONS)} 个语义向量。")

# 2. 对展平后的所有问题进行向量化
EMB = model.encode(FLAT_QUESTIONS, normalize_embeddings=True)


def search(q, top_k=5):
    """
    搜索相似问题，返回多个结果
    """
    if not model or EMB is None:
        return [], []

    try:
        # 编码用户问题
        q_emb = model.encode(q, normalize_embeddings=True)

        # 计算与所有问法（标准+别名）的相似度
        scores = util.cos_sim(q_emb, EMB)[0]

        # 获取得分最高的 top_k 个索引
        top_indices = scores.argsort(descending=True)[:top_k]

        results = []
        result_scores = []
        seen_ids = set()  # 用于去重，防止匹配到同一个知识条目的多个问法

        for idx in top_indices:
            score = float(scores[idx])
            matched_row = FLAT_MAPPING[int(idx)]
            row_id = matched_row['id']

            # 只保留分数 > 0.3 且还没出现过的知识条目
            if score > 0.3 and row_id not in seen_ids:
                results.append(matched_row)
                result_scores.append(score)
                seen_ids.add(row_id)  # 标记此 ID 已添加

        print(f"搜索: '{q}' -> 命中 {len(results)} 条知识")
        return results, result_scores

    except Exception as e:
        print(f"搜索出错: {e}")
        return [], []