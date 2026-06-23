import { useState, useRef } from "react";

const generateId = () => Math.random().toString(36).substring(2, 10);

function App() {
  const [subject, setSubject] = useState("JVM");
  const [tone, setTone] = useState("친절하게");
  const [message, setMessage] = useState("");
  const [messages, setMessages] = useState([]);
  const [loading, setLoading] = useState(false);
  const sessionId = useRef(generateId());
  const eventSourceRef = useRef(null);  // EventSource 참조 (정리용)

  const handleChat = async () => {
    if (!message.trim()) return;
    setLoading(true);

    const userMessage = message;
    setMessage("");

    // 사용자 메시지 추가
    setMessages((prev) => [...prev, { role: "user", content: userMessage }]);

    // AI 응답 자리 미리 추가 (빈 문자열로 시작)
    setMessages((prev) => [...prev, { role: "ai", content: "" }]);

    // 기존 EventSource 정리
    if (eventSourceRef.current) {
      eventSourceRef.current.close();
    }

    const params = new URLSearchParams({
      subject,
      tone,
      message: userMessage,
      sessionId: sessionId.current,
    });

    // SSE 연결
    const es = new EventSource(`http://localhost:8080/chat/stream?${params}`);
    eventSourceRef.current = es;

    es.onmessage = (event) => {
      // 마지막 AI 메시지에 토큰 누적
      setMessages((prev) => {
        const updated = [...prev];
        updated[updated.length - 1] = {
          role: "ai",
          content: updated[updated.length - 1].content + event.data,
        };
        return updated;
      });
    };

    es.onerror = () => {
      es.close();
      setLoading(false);
    };
  };

  const handleKeyDown = (e) => {
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault();
      handleChat();
    }
  };

  const handleReset = () => {
    if (eventSourceRef.current) eventSourceRef.current.close();
    setMessages([]);
    sessionId.current = generateId();
  };

  return (
    <div className="container mt-5" style={{ maxWidth: "720px" }}>
      <h3 className="mb-4">🤖 EduAgent CH06 - 스트리밍</h3>

      <div className="row mb-3">
        <div className="col">
          <label className="form-label">전문 분야 (subject)</label>
          <input
            className="form-control"
            value={subject}
            onChange={(e) => setSubject(e.target.value)}
          />
        </div>
        <div className="col">
          <label className="form-label">말투 (tone)</label>
          <input
            className="form-control"
            value={tone}
            onChange={(e) => setTone(e.target.value)}
          />
        </div>
      </div>

      {/* 대화 히스토리 */}
      {messages.length > 0 && (
        <div
          className="border rounded p-3 mb-3"
          style={{ maxHeight: "400px", overflowY: "auto", background: "#f8f9fa" }}
        >
          {messages.map((msg, idx) => (
            <div
              key={idx}
              className={`mb-2 p-2 rounded ${
                msg.role === "user" ? "bg-primary text-white" : "bg-white border"
              }`}
            >
              <small className="fw-bold">{msg.role === "user" ? "나" : "AI"}</small>
              <pre style={{ whiteSpace: "pre-wrap", margin: 0, fontSize: "0.9rem" }}>
                {msg.content}
                {/* 스트리밍 중 커서 효과 */}
                {msg.role === "ai" && loading && idx === messages.length - 1 && (
                  <span style={{ borderRight: "2px solid #333", animation: "blink 1s infinite" }}>
                    &nbsp;
                  </span>
                )}
              </pre>
            </div>
          ))}
        </div>
      )}

      <div className="mb-3">
        <textarea
          className="form-control"
          rows={3}
          placeholder="질문을 입력하세요 (Enter로 전송)"
          value={message}
          onChange={(e) => setMessage(e.target.value)}
          onKeyDown={handleKeyDown}
          disabled={loading}
        />
      </div>

      <div className="d-flex gap-2">
        <button
          className="btn btn-primary"
          onClick={handleChat}
          disabled={loading}
        >
          {loading ? "응답 중..." : "전송"}
        </button>
        <button className="btn btn-outline-secondary" onClick={handleReset}>
          대화 초기화
        </button>
      </div>

      <div className="mt-2">
        <small className="text-muted">Session ID: {sessionId.current}</small>
      </div>
    </div>
  );
}

export default App;