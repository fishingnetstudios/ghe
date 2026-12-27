package io.github.fishingnetstudios.ghe.i18n;

import static java.util.Map.entry;

import java.util.Locale;
import java.util.Map;

// Every locale supplies the same messages, in record component order.
record DiagnosticMessages(
    String expected,
    String read,
    String yaml,
    String yamlLocation,
    String amountPositive,
    String amountRange,
    String material,
    String enchantment,
    String enchantmentLevel,
    String registryKey,
    String lightRange,
    String lightOrder,
    String boundsOrder,
    String fireworkColors,
    String effectDuration,
    String effectAmplifier,
    String nonnegative) {
  private static final Map<String, DiagnosticMessages> CATALOGS =
      Map.ofEntries(
          entry(
              "en",
              new DiagnosticMessages(
                  "Expected <expected>.",
                  "Could not read YAML.",
                  "Invalid YAML.",
                  "Invalid YAML at line <line>, column <column>.",
                  "Expected at least one item, got <actual>.",
                  "Expected <min>–<max> items, got <actual>.",
                  "<key> is unavailable as an item material.",
                  "Unknown enchantment <key>.",
                  "Expected a supported level for this item and enchantment.",
                  "Unknown <registry> entry <key>.",
                  "Expected light from 0 to 15, got <actual>.",
                  "Maximum light must be at least <min>.",
                  "Every maximum coordinate must be at least its minimum.",
                  "Expected at least one primary color.",
                  "Expected positive ticks or -1 for infinite duration.",
                  "Expected a zero-based amplifier from 0 to 255.",
                  "Expected a nonnegative value, got <actual>.")),
          entry(
              "de",
              new DiagnosticMessages(
                  "Erwartet: <expected>.",
                  "YAML konnte nicht gelesen werden.",
                  "Ungültiges YAML.",
                  "Ungültiges YAML in Zeile <line>, Spalte <column>.",
                  "Mindestens ein Gegenstand erwartet, erhalten: <actual>.",
                  "<min>–<max> Gegenstände erwartet, erhalten: <actual>.",
                  "<key> ist als Gegenstandsmaterial nicht verfügbar.",
                  "Unbekannte Verzauberung <key>.",
                  "Für diesen Gegenstand und diese Verzauberung wird eine unterstützte Stufe"
                      + " erwartet.",
                  "Unbekannter Eintrag <key> im Register <registry>.",
                  "Lichtwert von 0 bis 15 erwartet, erhalten: <actual>.",
                  "Der maximale Lichtwert muss mindestens <min> betragen.",
                  "Jede maximale Koordinate muss mindestens so groß sein wie ihr Minimum.",
                  "Mindestens eine Primärfarbe erwartet.",
                  "Positive Ticks oder -1 für unbegrenzte Dauer erwartet.",
                  "Ein Verstärkerwert von 0 bis 255 wird erwartet.",
                  "Ein nichtnegativer Wert wurde erwartet, erhalten: <actual>.")),
          entry(
              "fr",
              new DiagnosticMessages(
                  "Valeur attendue : <expected>.",
                  "Impossible de lire le YAML.",
                  "YAML invalide.",
                  "YAML invalide à la ligne <line>, colonne <column>.",
                  "Au moins un objet attendu, valeur reçue : <actual>.",
                  "Nombre d’objets attendu : <min>–<max>, valeur reçue : <actual>.",
                  "<key> est indisponible comme matériau d’objet.",
                  "Enchantement <key> inconnu.",
                  "Le niveau doit être pris en charge pour cet objet et cet enchantement.",
                  "Entrée <key> inconnue dans le registre <registry>.",
                  "Niveau de lumière attendu de 0 à 15, valeur reçue : <actual>.",
                  "Le niveau de lumière maximal doit être au moins égal à <min>.",
                  "Chaque coordonnée maximale doit être supérieure ou égale à son minimum.",
                  "Au moins une couleur principale est attendue.",
                  "Indiquez un nombre positif de ticks ou -1 pour une durée illimitée.",
                  "Indiquez un amplificateur de 0 à 255.",
                  "Une valeur positive ou nulle est attendue, valeur reçue : <actual>.")),
          entry(
              "zh-Hans",
              new DiagnosticMessages(
                  "应为 <expected>。",
                  "无法读取 YAML。",
                  "YAML 格式无效。",
                  "YAML 在第 <line> 行、第 <column> 列处无效。",
                  "至少需要一个物品，实际为 <actual>。",
                  "物品数量应为 <min>–<max>，实际为 <actual>。",
                  "<key> 无法用作物品材质。",
                  "未知的附魔 <key>。",
                  "请选择此物品和附魔支持的等级。",
                  "注册表 <registry> 中没有条目 <key>。",
                  "光照等级应为 0 到 15，实际为 <actual>。",
                  "最大光照等级必须至少为 <min>。",
                  "每个坐标的最大值必须大于或等于最小值。",
                  "至少需要一种主色。",
                  "请输入正数刻数，或用 -1 表示无限时长。",
                  "效果增幅值应为 0 到 255。",
                  "应为非负值，实际为 <actual>。")),
          entry(
              "zh-Hant",
              new DiagnosticMessages(
                  "應為 <expected>。",
                  "無法讀取 YAML。",
                  "YAML 格式無效。",
                  "YAML 在第 <line> 行、第 <column> 欄處無效。",
                  "至少需要一個物品，實際為 <actual>。",
                  "物品數量應為 <min>–<max>，實際為 <actual>。",
                  "<key> 無法用作物品材質。",
                  "未知的附魔 <key>。",
                  "請選擇此物品與附魔支援的等級。",
                  "登錄表 <registry> 中沒有項目 <key>。",
                  "亮度等級應為 0 至 15，實際為 <actual>。",
                  "最高亮度等級必須至少為 <min>。",
                  "各座標的最大值必須大於或等於最小值。",
                  "至少需要一種主色。",
                  "請輸入大於零的刻數，或以 -1 表示無限持續時間。",
                  "效果增幅值應為 0 至 255。",
                  "應為非負值，實際為 <actual>。")),
          entry(
              "nl",
              new DiagnosticMessages(
                  "Verwacht: <expected>.",
                  "Kan YAML niet lezen.",
                  "Ongeldige YAML.",
                  "Ongeldige YAML op regel <line>, kolom <column>.",
                  "Minstens één voorwerp verwacht, ontvangen: <actual>.",
                  "<min>–<max> voorwerpen verwacht, ontvangen: <actual>.",
                  "<key> is niet beschikbaar als materiaal voor een voorwerp.",
                  "Onbekende betovering <key>.",
                  "Kies een niveau dat dit voorwerp en deze betovering ondersteunen.",
                  "Onbekend item <key> in register <registry>.",
                  "Lichtniveau van 0 tot 15 verwacht, ontvangen: <actual>.",
                  "Het maximale lichtniveau moet minstens <min> zijn.",
                  "Elke maximale coördinaat moet minstens gelijk zijn aan het minimum.",
                  "Er wordt minstens één hoofdkleur verwacht.",
                  "Gebruik een positief aantal ticks of -1 voor onbeperkte duur.",
                  "Kies een versterkingswaarde van 0 tot 255.",
                  "Een niet-negatieve waarde verwacht, ontvangen: <actual>.")),
          entry(
              "fi",
              new DiagnosticMessages(
                  "Odotettiin arvoa <expected>.",
                  "YAML-tiedostoa ei voitu lukea.",
                  "Virheellistä YAML-sisältöä.",
                  "YAML-virhe rivillä <line>, sarakkeessa <column>.",
                  "Odotettiin vähintään yhtä esinettä, saatiin <actual>.",
                  "Odotettiin <min>–<max> esinettä, saatiin <actual>.",
                  "<key> ei ole käytettävissä esineen materiaalina.",
                  "Tuntematon lumous <key>.",
                  "Valitse tälle esineelle ja lumoukselle tuettu taso.",
                  "Tuntematon merkintä <key> rekisterissä <registry>.",
                  "Odotettiin valotasoa 0–15, saatiin <actual>.",
                  "Suurimman valotason on oltava vähintään <min>.",
                  "Jokaisen koordinaatin enimmäisarvon on oltava vähintään sen vähimmäisarvo.",
                  "Tarvitaan vähintään yksi pääväri.",
                  "Anna positiivinen määrä pelipäivityksiä tai -1, jos kesto on rajaton.",
                  "Anna voimakkuusarvo väliltä 0–255.",
                  "Odotettiin ei-negatiivista arvoa, saatiin <actual>.")),
          entry(
              "pl",
              new DiagnosticMessages(
                  "Oczekiwano wartości: <expected>.",
                  "Nie można odczytać pliku YAML.",
                  "Nieprawidłowy YAML.",
                  "Nieprawidłowy YAML w wierszu <line>, kolumnie <column>.",
                  "Oczekiwano co najmniej jednego przedmiotu, otrzymano <actual>.",
                  "Oczekiwano <min>–<max> przedmiotów, otrzymano <actual>.",
                  "<key> nie jest dostępny jako materiał przedmiotu.",
                  "Nieznane zaklęcie <key>.",
                  "Wybierz poziom obsługiwany przez ten przedmiot i zaklęcie.",
                  "Nieznany wpis <key> w rejestrze <registry>.",
                  "Oczekiwano poziomu światła od 0 do 15, otrzymano <actual>.",
                  "Maksymalny poziom światła musi wynosić co najmniej <min>.",
                  "Maksimum każdej współrzędnej musi być co najmniej równe jej minimum.",
                  "Wymagany jest co najmniej jeden kolor podstawowy.",
                  "Podaj dodatnią liczbę ticków lub -1 dla nieograniczonego czasu trwania.",
                  "Podaj wartość wzmocnienia od 0 do 255.",
                  "Oczekiwano wartości nieujemnej, otrzymano <actual>.")),
          entry(
              "ru",
              new DiagnosticMessages(
                  "Ожидалось значение: <expected>.",
                  "Не удалось прочитать YAML.",
                  "Некорректный YAML.",
                  "Некорректный YAML в строке <line>, столбце <column>.",
                  "Ожидался хотя бы один предмет, получено: <actual>.",
                  "Ожидалось <min>–<max> предметов, получено: <actual>.",
                  "<key> нельзя использовать как материал предмета.",
                  "Неизвестное зачарование <key>.",
                  "Выберите уровень, поддерживаемый этим предметом и зачарованием.",
                  "Неизвестная запись <key> в реестре <registry>.",
                  "Ожидался уровень освещения от 0 до 15, получено: <actual>.",
                  "Максимальный уровень освещения должен быть не ниже <min>.",
                  "Максимум каждой координаты должен быть не меньше её минимума.",
                  "Требуется хотя бы один основной цвет.",
                  "Укажите положительное число тактов или -1 для бесконечной длительности.",
                  "Укажите значение усиления от 0 до 255.",
                  "Ожидалось неотрицательное значение, получено: <actual>.")),
          entry(
              "ja",
              new DiagnosticMessages(
                  "必要な値: <expected>。",
                  "YAML を読み込めませんでした。",
                  "無効な YAML です。",
                  "YAML の <line> 行 <column> 列にエラーがあります。",
                  "アイテムは 1 個以上必要です。指定値: <actual>。",
                  "アイテム数は <min>～<max> 個にしてください。指定値: <actual>。",
                  "<key> はアイテムの素材として使用できません。",
                  "不明なエンチャント <key> です。",
                  "このアイテムとエンチャントに対応するレベルを指定してください。",
                  "レジストリ <registry> に <key> がありません。",
                  "明るさは 0～15 にしてください。指定値: <actual>。",
                  "明るさの最大値は <min> 以上にしてください。",
                  "各座標の最大値は最小値以上にしてください。",
                  "主色を 1 色以上指定してください。",
                  "正のティック数を指定してください。無期限にするには -1 を指定します。",
                  "効果の強度は 0～255 にしてください。",
                  "0 以上の値が必要です。指定値: <actual>。")),
          entry(
              "pt",
              new DiagnosticMessages(
                  "Valor esperado: <expected>.",
                  "Não foi possível ler o YAML.",
                  "YAML inválido.",
                  "YAML inválido na linha <line>, coluna <column>.",
                  "Era esperado pelo menos um item. Valor recebido: <actual>.",
                  "Eram esperados de <min> a <max> itens. Valor recebido: <actual>.",
                  "<key> não está disponível como material de item.",
                  "Encantamento desconhecido: <key>.",
                  "Escolha um nível compatível com este item e encantamento.",
                  "Entrada <key> desconhecida no registro <registry>.",
                  "Era esperado um nível de luz de 0 a 15. Valor recebido: <actual>.",
                  "O nível máximo de luz deve ser pelo menos <min>.",
                  "O máximo de cada coordenada deve ser maior ou igual ao seu mínimo.",
                  "É necessária pelo menos uma cor principal.",
                  "Informe um número positivo de ticks ou -1 para duração infinita.",
                  "Informe um valor de amplificação de 0 a 255.",
                  "Era esperado um valor não negativo. Valor recebido: <actual>.")),
          entry(
              "hi",
              new DiagnosticMessages(
                  "अपेक्षित मान: <expected>।",
                  "YAML पढ़ा नहीं जा सका।",
                  "अमान्य YAML।",
                  "पंक्ति <line>, स्तंभ <column> पर YAML अमान्य है।",
                  "कम से कम एक आइटम अपेक्षित था, मिला <actual>।",
                  "<min>–<max> आइटम अपेक्षित थे, मिले <actual>।",
                  "<key> आइटम की सामग्री के रूप में उपलब्ध नहीं है।",
                  "अज्ञात मंत्र <key>।",
                  "इस आइटम और मंत्र के लिए समर्थित स्तर चुनें।",
                  "रजिस्ट्री <registry> में अज्ञात प्रविष्टि <key>।",
                  "प्रकाश स्तर 0 से 15 तक होना चाहिए, मिला <actual>।",
                  "अधिकतम प्रकाश स्तर कम से कम <min> होना चाहिए।",
                  "हर निर्देशांक का अधिकतम मान उसके न्यूनतम मान से कम नहीं होना चाहिए।",
                  "कम से कम एक मुख्य रंग आवश्यक है।",
                  "धनात्मक टिक संख्या या असीमित अवधि के लिए -1 दें।",
                  "प्रभाव की तीव्रता का मान 0 से 255 तक होना चाहिए।",
                  "गैर-ऋणात्मक मान अपेक्षित था, मिला <actual>।")),
          entry(
              "ko",
              new DiagnosticMessages(
                  "필요한 값: <expected>.",
                  "YAML을 읽을 수 없습니다.",
                  "잘못된 YAML입니다.",
                  "YAML의 <line>행 <column>열에 오류가 있습니다.",
                  "아이템이 하나 이상 필요합니다. 입력값: <actual>.",
                  "아이템 수는 <min>~<max>개여야 합니다. 입력값: <actual>.",
                  "<key>은(는) 아이템 재료로 사용할 수 없습니다.",
                  "알 수 없는 마법 부여 <key>입니다.",
                  "이 아이템과 마법 부여에서 지원하는 레벨을 지정하세요.",
                  "레지스트리 <registry>에 항목 <key>이(가) 없습니다.",
                  "밝기는 0~15여야 합니다. 입력값: <actual>.",
                  "최대 밝기는 <min> 이상이어야 합니다.",
                  "각 좌표의 최댓값은 최솟값 이상이어야 합니다.",
                  "주 색상이 하나 이상 필요합니다.",
                  "양수인 틱 수를 지정하세요. 무한 지속 시간은 -1로 지정합니다.",
                  "효과 강도는 0~255여야 합니다.",
                  "0 이상의 값이 필요합니다. 입력값: <actual>.")),
          entry(
              "cs",
              new DiagnosticMessages(
                  "Očekávaná hodnota: <expected>.",
                  "YAML se nepodařilo načíst.",
                  "Neplatný YAML.",
                  "Neplatný YAML na řádku <line>, ve sloupci <column>.",
                  "Očekává se alespoň jeden předmět, zadáno: <actual>.",
                  "Očekává se <min>–<max> předmětů, zadáno: <actual>.",
                  "<key> nelze použít jako materiál předmětu.",
                  "Neznámé očarování <key>.",
                  "Zvolte úroveň podporovanou tímto předmětem a očarováním.",
                  "Neznámá položka <key> v registru <registry>.",
                  "Očekává se úroveň světla od 0 do 15, zadáno: <actual>.",
                  "Maximální úroveň světla musí být alespoň <min>.",
                  "Maximum každé souřadnice musí být nejméně rovno jejímu minimu.",
                  "Očekává se alespoň jedna hlavní barva.",
                  "Zadejte kladný počet ticků nebo -1 pro neomezenou dobu trvání.",
                  "Zadejte zesílení od 0 do 255.",
                  "Očekává se nezáporná hodnota, zadáno: <actual>.")),
          entry(
              "tr",
              new DiagnosticMessages(
                  "Beklenen değer: <expected>.",
                  "YAML okunamadı.",
                  "Geçersiz YAML.",
                  "YAML, <line>. satırın <column>. sütununda geçersiz.",
                  "En az bir eşya bekleniyordu, alınan: <actual>.",
                  "<min>–<max> eşya bekleniyordu, alınan: <actual>.",
                  "<key> eşya malzemesi olarak kullanılamaz.",
                  "Bilinmeyen büyü: <key>.",
                  "Bu eşya ve büyü için desteklenen bir seviye seçin.",
                  "<registry> kayıt defterinde bilinmeyen girdi: <key>.",
                  "0 ile 15 arasında ışık seviyesi bekleniyordu, alınan: <actual>.",
                  "En yüksek ışık seviyesi en az <min> olmalıdır.",
                  "Her koordinatın en büyük değeri, en küçük değerinden az olamaz.",
                  "En az bir ana renk gereklidir.",
                  "Pozitif bir tik sayısı veya sonsuz süre için -1 girin.",
                  "0 ile 255 arasında bir etki gücü değeri girin.",
                  "Negatif olmayan bir değer bekleniyordu, alınan: <actual>.")),
          entry(
              "vi",
              new DiagnosticMessages(
                  "Giá trị cần nhập: <expected>.",
                  "Không thể đọc YAML.",
                  "YAML không hợp lệ.",
                  "YAML không hợp lệ tại dòng <line>, cột <column>.",
                  "Cần ít nhất một vật phẩm, nhận được <actual>.",
                  "Cần từ <min> đến <max> vật phẩm, nhận được <actual>.",
                  "Không thể dùng <key> làm chất liệu vật phẩm.",
                  "Không tìm thấy phù phép <key>.",
                  "Chọn cấp độ được hỗ trợ cho vật phẩm và phù phép này.",
                  "Không tìm thấy mục <key> trong sổ đăng ký <registry>.",
                  "Mức ánh sáng phải từ 0 đến 15, nhận được <actual>.",
                  "Mức ánh sáng tối đa phải ít nhất là <min>.",
                  "Giá trị tối đa của mỗi tọa độ phải lớn hơn hoặc bằng giá trị tối thiểu tương"
                      + " ứng.",
                  "Cần ít nhất một màu chính.",
                  "Nhập số tick dương hoặc -1 để có thời lượng vô hạn.",
                  "Nhập mức khuếch đại hiệu ứng từ 0 đến 255.",
                  "Cần giá trị không âm, nhận được <actual>.")),
          entry(
              "it",
              new DiagnosticMessages(
                  "Valore previsto: <expected>.",
                  "Impossibile leggere lo YAML.",
                  "YAML non valido.",
                  "YAML non valido alla riga <line>, colonna <column>.",
                  "Era previsto almeno un oggetto, valore ricevuto: <actual>.",
                  "Erano previsti da <min> a <max> oggetti, valore ricevuto: <actual>.",
                  "<key> non è disponibile come materiale per oggetti.",
                  "Incantesimo <key> sconosciuto.",
                  "Scegli un livello supportato per questo oggetto e incantesimo.",
                  "Voce <key> sconosciuta nel registro <registry>.",
                  "Era previsto un livello di luce da 0 a 15, valore ricevuto: <actual>.",
                  "Il livello massimo di luce deve essere almeno <min>.",
                  "Il massimo di ogni coordinata deve essere maggiore o uguale al suo minimo.",
                  "È richiesto almeno un colore principale.",
                  "Inserisci un numero positivo di tick o -1 per una durata illimitata.",
                  "Inserisci un valore di amplificazione da 0 a 255.",
                  "Era previsto un valore non negativo, valore ricevuto: <actual>.")),
          entry(
              "es",
              new DiagnosticMessages(
                  "Valor esperado: <expected>.",
                  "No se pudo leer el YAML.",
                  "YAML no válido.",
                  "YAML no válido en la línea <line>, columna <column>.",
                  "Se esperaba al menos un objeto, se recibió <actual>.",
                  "Se esperaban entre <min> y <max> objetos, se recibió <actual>.",
                  "<key> no está disponible como material de objeto.",
                  "Encantamiento <key> desconocido.",
                  "Elige un nivel compatible con este objeto y encantamiento.",
                  "Entrada <key> desconocida en el registro <registry>.",
                  "Se esperaba un nivel de luz de 0 a 15, se recibió <actual>.",
                  "El nivel máximo de luz debe ser de al menos <min>.",
                  "El máximo de cada coordenada debe ser mayor o igual a su mínimo.",
                  "Se requiere al menos un color principal.",
                  "Indica un número positivo de ticks o -1 para una duración ilimitada.",
                  "Indica un valor de amplificación de 0 a 255.",
                  "Se esperaba un valor no negativo, se recibió <actual>.")),
          entry(
              "sv",
              new DiagnosticMessages(
                  "Förväntat värde: <expected>.",
                  "Det gick inte att läsa YAML.",
                  "Ogiltig YAML.",
                  "Ogiltig YAML på rad <line>, kolumn <column>.",
                  "Minst ett föremål förväntades, fick <actual>.",
                  "<min>–<max> föremål förväntades, fick <actual>.",
                  "<key> är inte tillgängligt som föremålsmaterial.",
                  "Okänd förtrollning <key>.",
                  "Välj en nivå som stöds för det här föremålet och den här förtrollningen.",
                  "Okänd post <key> i registret <registry>.",
                  "Ljusnivå från 0 till 15 förväntades, fick <actual>.",
                  "Den högsta ljusnivån måste vara minst <min>.",
                  "Varje koordinats maxvärde måste vara minst lika stort som dess minvärde.",
                  "Minst en huvudfärg krävs.",
                  "Ange ett positivt antal tick eller -1 för obegränsad varaktighet.",
                  "Ange en förstärkning från 0 till 255.",
                  "Ett icke-negativt värde förväntades, fick <actual>.")),
          entry(
              "id",
              new DiagnosticMessages(
                  "Nilai yang diharapkan: <expected>.",
                  "YAML tidak dapat dibaca.",
                  "YAML tidak valid.",
                  "YAML tidak valid pada baris <line>, kolom <column>.",
                  "Diperlukan setidaknya satu item, tetapi ditemukan <actual>.",
                  "Diperlukan <min>–<max> item, tetapi ditemukan <actual>.",
                  "<key> tidak tersedia sebagai bahan item.",
                  "Pesona <key> tidak dikenal.",
                  "Pilih tingkat yang didukung untuk item dan pesona ini.",
                  "Entri <key> tidak dikenal dalam registri <registry>.",
                  "Tingkat cahaya harus antara 0 dan 15, tetapi nilainya <actual>.",
                  "Tingkat cahaya maksimum harus minimal <min>.",
                  "Nilai maksimum setiap koordinat harus lebih besar dari atau sama dengan nilai"
                      + " minimumnya.",
                  "Diperlukan setidaknya satu warna utama.",
                  "Masukkan jumlah tick positif atau -1 untuk durasi tanpa batas.",
                  "Masukkan nilai penguat dari 0 hingga 255.",
                  "Nilai harus tidak negatif, tetapi ditemukan <actual>.")),
          entry(
              "ms",
              new DiagnosticMessages(
                  "Nilai yang dijangka: <expected>.",
                  "YAML tidak dapat dibaca.",
                  "YAML tidak sah.",
                  "YAML tidak sah pada baris <line>, lajur <column>.",
                  "Sekurang-kurangnya satu item diperlukan, tetapi <actual> diterima.",
                  "<min>–<max> item diperlukan, tetapi <actual> diterima.",
                  "<key> tidak tersedia sebagai bahan item.",
                  "Pesona <key> tidak dikenali.",
                  "Pilih tahap yang disokong untuk item dan pesona ini.",
                  "Entri <key> tidak dikenali dalam daftar <registry>.",
                  "Aras cahaya mestilah antara 0 hingga 15, tetapi <actual> diterima.",
                  "Aras cahaya maksimum mestilah sekurang-kurangnya <min>.",
                  "Nilai maksimum setiap koordinat mestilah sekurang-kurangnya sama dengan nilai"
                      + " minimumnya.",
                  "Sekurang-kurangnya satu warna utama diperlukan.",
                  "Masukkan bilangan tik positif atau -1 untuk tempoh tanpa had.",
                  "Masukkan nilai penguat dari 0 hingga 255.",
                  "Nilai bukan negatif diperlukan, tetapi <actual> diterima.")),
          entry(
              "ta",
              new DiagnosticMessages(
                  "எதிர்பார்க்கப்படும் மதிப்பு: <expected>.",
                  "YAML கோப்பைப் படிக்க முடியவில்லை.",
                  "செல்லுபடியாகாத YAML.",
                  "வரி <line>, நெடுவரிசை <column> இல் YAML செல்லுபடியாகவில்லை.",
                  "குறைந்தது ஒரு பொருள் தேவை, கிடைத்தது <actual>.",
                  "<min> முதல் <max> வரை பொருட்கள் தேவை, கிடைத்தது <actual>.",
                  "<key> பொருளுக்கான மூலப்பொருளாகக் கிடைக்கவில்லை.",
                  "அறியப்படாத மந்திரம் <key>.",
                  "இந்தப் பொருளுக்கும் மந்திரத்துக்கும் ஆதரிக்கப்படும் நிலையைத் தேர்ந்தெடுக்கவும்.",
                  "<registry> பதிவகத்தில் <key> என்ற பதிவு இல்லை.",
                  "ஒளி நிலை 0 முதல் 15 வரை இருக்க வேண்டும், கிடைத்தது <actual>.",
                  "அதிகபட்ச ஒளி நிலை குறைந்தது <min> ஆக இருக்க வேண்டும்.",
                  "ஒவ்வொரு ஆயத்தொலைவின் அதிகபட்ச மதிப்பும் அதன் குறைந்தபட்ச மதிப்புக்குச் சமமாகவோ"
                      + " அதிகமாகவோ இருக்க வேண்டும்.",
                  "குறைந்தது ஒரு முதன்மை நிறம் தேவை.",
                  "நேர்மறையான டிக் எண்ணிக்கையை அல்லது வரம்பற்ற கால அளவுக்கு -1 ஐ உள்ளிடவும்.",
                  "விளைவின் வலிமையை 0 முதல் 255 வரை உள்ளிடவும்.",
                  "எதிர்மறையற்ற மதிப்பு தேவை, கிடைத்தது <actual>.")));

  static DiagnosticMessages select(Locale locale) {
    String language = locale.getLanguage();
    if (language.equals("zh")) {
      String script = locale.getScript();
      if (script.isEmpty()) {
        script =
            switch (locale.getCountry()) {
              case "TW", "HK", "MO" -> "Hant";
              default -> "Hans";
            };
      }
      language += "-" + script;
    }
    return CATALOGS.getOrDefault(language, CATALOGS.get("en"));
  }

  String message(String key) {
    return switch (key) {
      case "ghe.config.expected" -> expected;
      case "ghe.config.read" -> read;
      case "ghe.config.yaml" -> yaml;
      case "ghe.config.yaml_location" -> yamlLocation;
      case "ghe.config.item.amount_positive" -> amountPositive;
      case "ghe.config.item.amount_range" -> amountRange;
      case "ghe.config.item.material" -> material;
      case "ghe.config.item.enchantment" -> enchantment;
      case "ghe.config.item.enchantment_level" -> enchantmentLevel;
      case "ghe.config.registry_key" -> registryKey;
      case "ghe.config.light_range" -> lightRange;
      case "ghe.config.light_order" -> lightOrder;
      case "ghe.config.bounds_order" -> boundsOrder;
      case "ghe.config.firework_colors" -> fireworkColors;
      case "ghe.config.effect_duration" -> effectDuration;
      case "ghe.config.effect_amplifier" -> effectAmplifier;
      case "ghe.config.nonnegative" -> nonnegative;
      case "ghe.config.invalid" -> "<reason>";
      default -> null;
    };
  }
}
