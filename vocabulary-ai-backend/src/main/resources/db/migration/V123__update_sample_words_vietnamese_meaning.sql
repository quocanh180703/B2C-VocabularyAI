-- Update Vietnamese meanings for sample words seeded in V3__insert_initial_data.sql
-- and sync any words rows that still store English definitions instead of Vietnamese meanings.

UPDATE words SET meaning = 'doanh nhân, người khởi nghiệp' WHERE LOWER(word) = 'entrepreneur' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'A person who%');
UPDATE words SET meaning = 'sự đàm phán, thương lượng' WHERE LOWER(word) = 'negotiation' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'Discussion aimed%');
UPDATE words SET meaning = 'doanh thu, thu nhập' WHERE LOWER(word) = 'revenue' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'Income generated%');

UPDATE words SET meaning = 'thuật toán' WHERE LOWER(word) = 'algorithm' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'A step-by-step%');
UPDATE words SET meaning = 'cơ sở dữ liệu' WHERE LOWER(word) = 'database' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'An organized collection%');
UPDATE words SET meaning = 'an ninh mạng' WHERE LOWER(word) = 'cybersecurity' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'Protection of computer%');

UPDATE words SET meaning = 'lịch trình, hành trình' WHERE LOWER(word) = 'itinerary' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'A planned route%');
UPDATE words SET meaning = 'chỗ ở, nơi lưu trú' WHERE LOWER(word) = 'accommodation' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'A place where%');
UPDATE words SET meaning = 'thị thực, visa' WHERE LOWER(word) = 'visa' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'Official permission%');

UPDATE words SET meaning = 'sự chẩn đoán' WHERE LOWER(word) = 'diagnosis' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'Identification of%');
UPDATE words SET meaning = 'sự tiêm chủng' WHERE LOWER(word) = 'vaccination' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'Treatment with a vaccine%');
UPDATE words SET meaning = 'triệu chứng' WHERE LOWER(word) = 'symptom' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'A physical or mental%');

UPDATE words SET meaning = 'công thức nấu ăn' WHERE LOWER(word) = 'recipe' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'A set of instructions%');
UPDATE words SET meaning = 'nguyên liệu, thành phần' WHERE LOWER(word) = 'ingredient' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'A food component%');
UPDATE words SET meaning = 'ẩm thực' WHERE LOWER(word) = 'cuisine' AND (meaning IS NULL OR meaning = definition OR meaning LIKE 'Food cooked in%');

UPDATE words w
JOIN cefr_words cw ON LOWER(w.word) = LOWER(cw.lemma)
SET w.meaning = TRIM(cw.vietnamese_meaning)
WHERE cw.vietnamese_meaning IS NOT NULL
  AND TRIM(cw.vietnamese_meaning) <> ''
  AND (w.meaning IS NULL OR TRIM(w.meaning) = '' OR w.meaning = w.definition);
