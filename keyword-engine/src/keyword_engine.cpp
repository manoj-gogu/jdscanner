#include <algorithm>
#include <cctype>
#include <set>
#include <sstream>
#include <string>
#include <unordered_map>
#include <vector>

static const std::set<std::string> STOP_WORDS = {
    "a","an","the","and","or","but","in","on","at","to","for","of","with",
    "is","are","was","were","be","been","have","has","had","do","does","did",
    "will","would","could","should","may","might","can","this","that","these",
    "those","i","we","you","he","she","they","it","its","our","your","their"
};

static std::string normalize(const std::string& word) {
    std::string out;
    out.reserve(word.size());
    for (char c : word) {
        if (std::isalpha(static_cast<unsigned char>(c)))
            out += static_cast<char>(std::tolower(static_cast<unsigned char>(c)));
    }
    return out;
}

std::vector<std::string> extract_keywords(const std::string& text, int top_n) {
    std::unordered_map<std::string, int> freq;
    std::istringstream ss(text);
    std::string token;
    while (ss >> token) {
        std::string w = normalize(token);
        if (w.size() >= 3 && STOP_WORDS.find(w) == STOP_WORDS.end())
            freq[w]++;
    }
    std::vector<std::pair<int, std::string>> ranked;
    ranked.reserve(freq.size());
    for (auto& [w, c] : freq)
        ranked.emplace_back(c, w);
    std::sort(ranked.rbegin(), ranked.rend());
    std::vector<std::string> result;
    for (int i = 0; i < std::min(top_n, (int)ranked.size()); ++i)
        result.push_back(ranked[i].second);
    return result;
}
