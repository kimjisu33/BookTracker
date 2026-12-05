<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${book.title} - 도서 상세 및 독후감</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f8f9fa; }
        .detail-cover { width: 140px; height: 200px; object-fit: cover; border-radius: 8px; box-shadow: 0 4px 10px rgba(0,0,0,0.15); }
    </style>
</head>
<body>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">📚 BookTracker</a>
        <div class="d-flex">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-light btn-sm">목록으로</a>
        </div>
    </div>
</nav>

<div class="container mb-5">
    <c:if test="${param.updated == 'true'}">
        <div class="alert alert-success">독서 진척도 및 독후감이 성공적으로 저장되었습니다.</div>
    </c:if>

    <div class="row g-4">
        <!-- 좌측: 도서 기본 정보 + 진척도/독후감 수정 -->
        <div class="col-lg-7">
            <div class="card border-0 shadow-sm p-4 mb-4">
                <div class="d-flex mb-4">
                    <img src="${not empty book.thumbnail ? book.thumbnail : 'https://via.placeholder.com/140x200?text=No+Image'}" class="detail-cover me-4" alt="표지">
                    <div>
                        <span class="badge bg-primary mb-2">${book.statusLabel} (${book.progressPercent}%)</span>
                        <h4 class="fw-bold">${book.title}</h4>
                        <p class="text-muted mb-1">${book.authors} | ${book.publisher}</p>
                        <p class="small text-muted mb-2">ISBN: ${book.isbn}</p>
                        <p class="small text-secondary">${book.contents}</p>
                    </div>
                </div>

                <hr>

                <form action="${pageContext.request.contextPath}/bookshelf/update" method="post">
                    <input type="hidden" name="shelfId" value="${book.shelfId}">
                    <h5 class="fw-bold mb-3">📝 독서 진척도 및 독후감 관리</h5>

                    <div class="row g-3 mb-3">
                        <div class="col-md-4">
                            <label class="form-label">독서 상태</label>
                            <select name="status" class="form-select">
                                <option value="BEFORE" ${book.status == 'BEFORE' ? 'selected' : ''}>읽기 전</option>
                                <option value="READING" ${book.status == 'READING' ? 'selected' : ''}>독서 중</option>
                                <option value="COMPLETED" ${book.status == 'COMPLETED' ? 'selected' : ''}>완독</option>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label">현재 읽은 페이지</label>
                            <input type="number" name="currentPage" class="form-control" value="${book.currentPage}" min="0" required>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label">전체 페이지 수</label>
                            <input type="number" name="totalPages" class="form-control" value="${book.totalPages}" min="1" required>
                        </div>
                    </div>

                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label">목표 완독일</label>
                            <input type="date" name="targetDate" class="form-control" value="${book.targetDate}">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">별점 평가</label>
                            <select name="rating" class="form-select">
                                <option value="0" ${book.rating == 0 ? 'selected' : ''}>평가 안 함</option>
                                <option value="5" ${book.rating == 5 ? 'selected' : ''}>★★★★★ (5점)</option>
                                <option value="4" ${book.rating == 4 ? 'selected' : ''}>★★★★☆ (4점)</option>
                                <option value="3" ${book.rating == 3 ? 'selected' : ''}>★★★☆☆ (3점)</option>
                                <option value="2" ${book.rating == 2 ? 'selected' : ''}>★★☆☆☆ (2점)</option>
                                <option value="1" ${book.rating == 1 ? 'selected' : ''}>★☆☆☆☆ (1점)</option>
                            </select>
                        </div>
                    </div>

                    <div class="mb-3">
                        <label class="form-label">나만의 독후감</label>
                        <textarea name="review" rows="4" class="form-control" placeholder="책을 읽고 느낀 점을 자유롭게 기록하세요...">${book.review}</textarea>
                    </div>

                    <div class="d-flex justify-content-between">
                        <button type="submit" class="btn btn-primary">변경사항 저장</button>
                    </div>
                </form>

                <form action="${pageContext.request.contextPath}/bookshelf/delete" method="post" class="mt-2 text-end" onsubmit="return confirm('정말 내 서재에서 이 도서를 삭제하시겠습니까?');">
                    <input type="hidden" name="shelfId" value="${book.shelfId}">
                    <button type="submit" class="btn btn-sm btn-outline-danger">서재에서 삭제</button>
                </form>
            </div>
        </div>

        <!-- 우측: 인상 깊은 구절 / 독서 노트 -->
        <div class="col-lg-5">
            <div class="card border-0 shadow-sm p-4">
                <h5 class="fw-bold mb-3">🔖 인상 깊은 구절 & 독서 노트</h5>
                <form action="${pageContext.request.contextPath}/memo/add" method="post" class="mb-4">
                    <input type="hidden" name="shelfId" value="${book.shelfId}">
                    <div class="mb-2">
                        <input type="number" name="pageNum" class="form-control form-control-sm" placeholder="페이지 번호 (예: 124)">
                    </div>
                    <div class="mb-2">
                        <textarea name="quoteText" rows="2" class="form-control form-control-sm" placeholder="인상 깊은 문장을 기록하세요..." required></textarea>
                    </div>
                    <div class="mb-2">
                        <input type="text" name="thoughtText" class="form-control form-control-sm" placeholder="나의 짧은 생각 (선택)">
                    </div>
                    <div class="d-grid">
                        <button type="submit" class="btn btn-sm btn-dark">+ 구절 추가</button>
                    </div>
                </form>

                <c:choose>
                    <c:when test="${empty memos}">
                        <p class="text-muted small text-center py-3">아직 등록된 독서 노트가 없습니다.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="list-group">
                            <c:forEach var="m" items="${memos}">
                                <div class="list-group-item">
                                    <div class="d-flex justify-content-between align-items-center mb-1">
                                        <span class="badge bg-secondary">p.${m.pageNum}</span>
                                        <form action="${pageContext.request.contextPath}/memo/delete" method="post" class="d-inline">
                                            <input type="hidden" name="shelfId" value="${book.shelfId}">
                                            <input type="hidden" name="memoId" value="${m.memoId}">
                                            <button type="submit" class="btn btn-link text-danger p-0 small text-decoration-none">삭제</button>
                                        </form>
                                    </div>
                                    <blockquote class="mb-1 small fw-bold">"${m.quoteText}"</blockquote>
                                    <c:if test="${not empty m.thoughtText}">
                                        <div class="small text-muted">↳ ${m.thoughtText}</div>
                                    </c:if>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
