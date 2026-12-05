<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>도서 검색 - BookTracker</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background-color: #f8f9fa; }
        .search-cover { width: 100px; height: 145px; object-fit: cover; border-radius: 6px; }
    </style>
</head>
<body>

<nav class="navbar navbar-expand-lg navbar-dark bg-dark mb-4">
    <div class="container">
        <a class="navbar-brand fw-bold" href="${pageContext.request.contextPath}/dashboard">📚 BookTracker</a>
        <div class="d-flex">
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline-light btn-sm">내 서재로 돌아가기</a>
        </div>
    </div>
</nav>

<div class="container mb-5">
    <div class="card border-0 shadow-sm p-4 mb-4">
        <h4 class="fw-bold mb-3">🔍 책 검색</h4>
        <form action="${pageContext.request.contextPath}/search" method="get" class="row g-2">
            <div class="col-md-2">
                <select name="target" class="form-select">
                    <option value="all" ${target == 'all' ? 'selected' : ''}>전체</option>
                    <option value="title" ${target == 'title' ? 'selected' : ''}>도서명</option>
                    <option value="person" ${target == 'person' ? 'selected' : ''}>저자</option>
                    <option value="isbn" ${target == 'isbn' ? 'selected' : ''}>ISBN</option>
                </select>
            </div>
            <div class="col-md-8">
                <input type="text" name="query" value="${query}" class="form-control" placeholder="검색할 도서명, 저자 또는 ISBN을 입력하세요..." required>
            </div>
            <div class="col-md-2 d-grid">
                <button type="submit" class="btn btn-primary">검색하기</button>
            </div>
        </form>
    </div>

    <c:if test="${not empty errorMessage}">
        <div class="alert alert-danger">${errorMessage}</div>
    </c:if>

    <div class="row g-3">
        <c:forEach var="book" items="${books}" varStatus="st">
            <div class="col-md-6">
                <div class="card border-0 shadow-sm h-100">
                    <div class="card-body d-flex">
                        <img src="${not empty book.thumbnail ? book.thumbnail : 'https://via.placeholder.com/100x145?text=No+Image'}" class="search-cover me-3" alt="표지">
                        <div class="flex-grow-1 d-flex flex-column justify-content-between">
                            <div>
                                <h6 class="fw-bold mb-1">${book.title}</h6>
                                <div class="small text-muted mb-1">${book.authors} | ${book.publisher}</div>
                                <div class="small mb-2">
                                    정가: <del class="text-muted"><fmt:formatNumber value="${book.price}" pattern="#,###"/>원</del>
                                    <c:if test="${book.salePrice > 0}">
                                        → <strong class="text-primary"><fmt:formatNumber value="${book.salePrice}" pattern="#,###"/>원</strong>
                                    </c:if>
                                </div>
                                <p class="small text-secondary text-truncate" style="max-width: 340px;">${book.contents}</p>
                            </div>
                            <div class="text-end">
                                <button type="button" class="btn btn-sm btn-success" data-bs-toggle="modal" data-bs-target="#addModal${st.index}">
                                    + 내 서재에 담기
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- 서재 등록 모달 -->
            <div class="modal fade" id="addModal${st.index}" tabindex="-1">
                <div class="modal-dialog">
                    <form action="${pageContext.request.contextPath}/bookshelf/add" method="post" class="modal-content">
                        <div class="modal-header">
                            <h5 class="modal-title fw-bold">내 서재에 도서 등록</h5>
                            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                        </div>
                        <div class="modal-body">
                            <input type="hidden" name="isbn" value="${book.isbn}">
                            <input type="hidden" name="title" value="${book.title}">
                            <input type="hidden" name="authors" value="${book.authors}">
                            <input type="hidden" name="publisher" value="${book.publisher}">
                            <input type="hidden" name="price" value="${book.price}">
                            <input type="hidden" name="salePrice" value="${book.salePrice}">
                            <input type="hidden" name="thumbnail" value="${book.thumbnail}">
                            <input type="hidden" name="contents" value="${book.contents}">

                            <p class="fw-bold text-primary mb-3">${book.title}</p>

                            <div class="mb-3">
                                <label class="form-label">독서 상태</label>
                                <select name="status" class="form-select">
                                    <option value="BEFORE">읽기 전</option>
                                    <option value="READING" selected>독서 중</option>
                                    <option value="COMPLETED">완독</option>
                                </select>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">전체 페이지 수</label>
                                <input type="number" name="totalPages" class="form-control" value="300" min="1" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">목표 완독일</label>
                                <input type="date" name="targetDate" class="form-control">
                            </div>
                        </div>
                        <div class="modal-footer">
                            <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">취소</button>
                            <button type="submit" class="btn btn-primary">서재에 저장</button>
                        </div>
                    </form>
                </div>
            </div>
        </c:forEach>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>
