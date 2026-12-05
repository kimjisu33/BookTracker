<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>북트래커 (BookTracker) - 나만의 스마트 독서 대시보드</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f8f9fa; }
        .book-cover { width: 70px; height: 100px; object-fit: cover; border-radius: 4px; box-shadow: 0 2px 5px rgba(0,0,0,0.12); }
        .stat-card { border: none; border-radius: 12px; box-shadow: 0 2px 10px rgba(0,0,0,0.05); }
    </style>
</head>
<body>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">📚 BookTracker</a>
        <div class="d-flex">
            <a href="${pageContext.request.contextPath}/search" class="btn btn-primary btn-sm">+ 새 도서 검색 및 등록</a>
        </div>
    </div>
</nav>

<div class="container mb-5">
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger">${errorMessage}</div>
    </c:if>

    <!-- 1. 상단 통계 요약 카드 -->
    <div class="row g-3 mb-4">
        <div class="col-md-3">
            <div class="card stat-card p-3">
                <div class="text-muted small">총 등록 도서</div>
                <div class="fs-3 fw-bold text-dark">${stats.totalBooks != null ? stats.totalBooks : 0}권</div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card stat-card p-3">
                <div class="text-muted small">완독 도서</div>
                <div class="fs-3 fw-bold text-success">${stats.completedBooks != null ? stats.completedBooks : 0}권</div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card stat-card p-3">
                <div class="text-muted small">평균 별점</div>
                <div class="fs-3 fw-bold text-warning">★ ${stats.avgRating != null ? stats.avgRating : 0.0}</div>
            </div>
        </div>
        <div class="col-md-3">
            <div class="card stat-card p-3">
                <div class="text-muted small">누적 도서 절약 금액</div>
                <div class="fs-3 fw-bold text-primary">
                    <fmt:formatNumber value="${stats.totalSaved != null ? stats.totalSaved : 0}" pattern="#,###"/>원
                </div>
            </div>
        </div>
    </div>

    <!-- 2. 현재 독서 중인 도서 진척도 -->
    <c:if test="${not empty readingBooks}">
        <div class="card border-0 shadow-sm mb-4">
            <div class="card-header bg-white fw-bold">📖 현재 독서 중인 도서 진척도</div>
            <div class="card-body">
                <div class="row g-3">
                    <c:forEach var="rb" items="${readingBooks}">
                        <div class="col-md-6">
                            <div class="d-flex align-items-center p-2 border rounded bg-light">
                                <img src="${not empty rb.thumbnail ? rb.thumbnail : 'https://via.placeholder.com/70x100?text=No+Image'}" class="book-cover me-3" alt="표지">
                                <div class="flex-grow-1">
                                    <div class="d-flex justify-content-between">
                                        <a href="${pageContext.request.contextPath}/bookshelf/detail?id=${rb.shelfId}" class="fw-bold text-decoration-none text-dark">${rb.title}</a>
                                        <span class="badge bg-info text-dark">${rb.DDayLabel}</span>
                                    </div>
                                    <div class="small text-muted mb-2">${rb.authors} (${rb.currentPage} / ${rb.totalPages}p)</div>
                                    <div class="progress" style="height: 10px;">
                                        <div class="progress-bar bg-primary" style="width: ${rb.progressPercent}%"></div>
                                    </div>
                                    <div class="text-end small fw-bold text-primary mt-1">${rb.progressPercent}% 완독</div>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>
    </c:if>

    <!-- 3. 내 서재 목록 (필터/검색/정렬) -->
    <div class="card border-0 shadow-sm">
        <div class="card-header bg-white py-3">
            <div class="row align-items-center g-2">
                <div class="col-md-5">
                    <div class="btn-group" role="group">
                        <a href="?status=ALL&keyword=${currentKeyword}&sortBy=${currentSortBy}" class="btn btn-sm ${currentStatus == 'ALL' ? 'btn-dark' : 'btn-outline-dark'}">전체</a>
                        <a href="?status=BEFORE&keyword=${currentKeyword}&sortBy=${currentSortBy}" class="btn btn-sm ${currentStatus == 'BEFORE' ? 'btn-dark' : 'btn-outline-dark'}">읽기 전</a>
                        <a href="?status=READING&keyword=${currentKeyword}&sortBy=${currentSortBy}" class="btn btn-sm ${currentStatus == 'READING' ? 'btn-dark' : 'btn-outline-dark'}">독서 중</a>
                        <a href="?status=COMPLETED&keyword=${currentKeyword}&sortBy=${currentSortBy}" class="btn btn-sm ${currentStatus == 'COMPLETED' ? 'btn-dark' : 'btn-outline-dark'}">완독</a>
                    </div>
                </div>
                <div class="col-md-7">
                    <form action="${pageContext.request.contextPath}/dashboard" method="get" class="d-flex gap-2 justify-content-md-end">
                        <input type="hidden" name="status" value="${currentStatus}">
                        <select name="sortBy" class="form-select form-select-sm w-auto" onchange="this.form.submit()">
                            <option value="recent" ${currentSortBy == 'recent' ? 'selected' : ''}>최신 등록순</option>
                            <option value="rating" ${currentSortBy == 'rating' ? 'selected' : ''}>별점 높은순</option>
                            <option value="progress" ${currentSortBy == 'progress' ? 'selected' : ''}>완독률순</option>
                        </select>
                        <input type="text" name="keyword" value="${currentKeyword}" class="form-control form-control-sm w-auto" placeholder="제목 또는 저자 검색">
                        <button type="submit" class="btn btn-sm btn-secondary">검색</button>
                    </form>
                </div>
            </div>
        </div>

        <div class="card-body">
            <c:choose>
                <c:when test="${empty shelfList}">
                    <div class="text-center py-5 text-muted">
                        <p class="mb-3">서재에 등록된 도서가 없습니다.</p>
                        <a href="${pageContext.request.contextPath}/search" class="btn btn-primary">Daum 책 검색으로 첫 도서 등록하기</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="table-responsive">
                        <table class="table table-hover align-middle">
                            <thead class="table-light">
                                <tr>
                                    <th>표지</th>
                                    <th>도서 정보</th>
                                    <th>상태</th>
                                    <th>진척도</th>
                                    <th>목표일</th>
                                    <th>별점</th>
                                    <th>관리</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach var="item" items="${shelfList}">
                                    <tr>
                                        <td>
                                            <img src="${not empty item.thumbnail ? item.thumbnail : 'https://via.placeholder.com/70x100?text=No+Image'}" class="book-cover" alt="표지">
                                        </td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/bookshelf/detail?id=${item.shelfId}" class="fw-bold text-decoration-none text-dark fs-6">${item.title}</a>
                                            <div class="small text-muted">${item.authors} | ${item.publisher}</div>
                                        </td>
                                        <td>
                                            <span class="badge ${item.status == 'COMPLETED' ? 'bg-success' : (item.status == 'READING' ? 'bg-primary' : 'bg-secondary')}">
                                                ${item.statusLabel}
                                            </span>
                                        </td>
                                        <td style="min-width: 140px;">
                                            <div class="small">${item.currentPage} / ${item.totalPages}p (${item.progressPercent}%)</div>
                                            <div class="progress" style="height: 6px;">
                                                <div class="progress-bar" style="width: ${item.progressPercent}%"></div>
                                            </div>
                                        </td>
                                        <td><span class="badge bg-light text-dark border">${item.DDayLabel}</span></td>
                                        <td class="text-warning fw-bold">
                                            <c:choose>
                                                <c:when test="${item.rating > 0}">★ ${item.rating}</c:when>
                                                <c:otherwise><span class="text-muted fw-normal">-</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/bookshelf/detail?id=${item.shelfId}" class="btn btn-sm btn-outline-primary">상세/기록</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
