import React, { useState, useEffect, useCallback } from 'react';
import { Modal, Table, Badge, Spinner, Alert, Button } from 'react-bootstrap';
import type { CustomerResponse, TransactionHistoryResponse, Page } from '../services/api';
import { transactionApi } from '../services/api';

interface TransactionHistoryModalProps {
    show: boolean;
    customer: CustomerResponse | null;
    onHide: () => void;
}

const TRANSACTION_TYPE_MAP: Record<string, { label: string; variant: string }> = {
    DEPOSIT: { label: 'Nhập tiền ứng', variant: 'success' },
    ORDER_PAYMENT: { label: 'Thanh toán đơn', variant: 'warning' },
    DIRECT_PAYMENT: { label: 'Trả tiền mặt', variant: 'info' },
};

const formatCurrency = (amount: number) =>
    new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount);

const formatDateTime = (dateStr: string) =>
    new Date(dateStr).toLocaleString('vi-VN', {
        day: '2-digit', month: '2-digit', year: 'numeric',
        hour: '2-digit', minute: '2-digit',
    });

const PAGE_SIZE = 10;

const TransactionHistoryModal: React.FC<TransactionHistoryModalProps> = ({ show, customer, onHide }) => {
    const [transactions, setTransactions] = useState<TransactionHistoryResponse[]>([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);

    const fetchTransactions = useCallback(async (page: number) => {
        if (!customer) return;
        setLoading(true);
        setError(null);
        try {
            const res = await transactionApi.getByCustomer(customer.id, page, PAGE_SIZE);
            const data: Page<TransactionHistoryResponse> = res.data;
            setTransactions(data.content);
            setTotalPages(data.totalPages);
            setTotalElements(data.totalElements);
            setCurrentPage(page);
        } catch {
            setError('Không thể tải lịch sử giao dịch. Vui lòng thử lại.');
        } finally {
            setLoading(false);
        }
    }, [customer]);

    useEffect(() => {
        if (show && customer) {
            setCurrentPage(0);
            fetchTransactions(0);
        }
    }, [show, customer, fetchTransactions]);

    const handleClose = () => {
        setTransactions([]);
        setCurrentPage(0);
        setTotalPages(0);
        setTotalElements(0);
        setError(null);
        onHide();
    };

    return (
        <Modal show={show} onHide={handleClose} centered size="xl" scrollable>
            <Modal.Header closeButton className="border-bottom-0 pb-0">
                <div>
                    <Modal.Title className="fw-bold text-primary">
                        📋 Lịch sử Giao dịch
                    </Modal.Title>
                    {customer && (
                        <div className="mt-1 text-muted small">
                            <strong>{customer.name}</strong> — {customer.phone}
                        </div>
                    )}
                </div>
            </Modal.Header>

            {customer && (
                <div className="mx-3 mt-3 p-3 rounded-3" style={{ background: 'linear-gradient(135deg, #e8f5e9, #f3e5f5)' }}>
                    <div className="row g-3">
                        <div className="col-md-6">
                            <div className="d-flex align-items-center gap-2">
                                <span className="fs-4">💰</span>
                                <div>
                                    <div className="text-muted small">Số dư tiền ứng hiện tại</div>
                                    <div className="fw-bold text-success fs-5">
                                        {formatCurrency(customer.creditBalance)}
                                    </div>
                                </div>
                            </div>
                        </div>
                        <div className="col-md-6">
                            <div className="d-flex align-items-center gap-2">
                                <span className="fs-4">📊</span>
                                <div>
                                    <div className="text-muted small">Tổng số giao dịch</div>
                                    <div className="fw-bold fs-5">{totalElements}</div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
            )}

            <Modal.Body className="pt-3">
                {error && (
                    <Alert variant="danger" dismissible onClose={() => setError(null)}>
                        {error}
                    </Alert>
                )}

                {loading ? (
                    <div className="text-center py-5">
                        <Spinner animation="border" variant="primary" />
                        <div className="mt-2 text-muted">Đang tải dữ liệu...</div>
                    </div>
                ) : transactions.length === 0 ? (
                    <div className="text-center py-5 text-muted">
                        <div style={{ fontSize: '3rem' }}>📭</div>
                        <div className="mt-2">Chưa có giao dịch nào được ghi nhận</div>
                    </div>
                ) : (
                    <Table responsive hover className="align-middle mb-0">
                        <thead className="table-light">
                            <tr>
                                <th style={{ width: '50px' }}>#</th>
                                <th>Thời gian</th>
                                <th>Loại giao dịch</th>
                                <th className="text-end">Số tiền (VNĐ)</th>
                                <th className="text-end">Số dư sau GD (VNĐ)</th>
                                <th>Thực hiện bởi</th>
                            </tr>
                        </thead>
                        <tbody>
                            {transactions.map((tx, idx) => {
                                const typeInfo = TRANSACTION_TYPE_MAP[tx.transactionType] || { label: tx.transactionType, variant: 'secondary' };
                                const isDeposit = tx.transactionType === 'DEPOSIT';
                                return (
                                    <tr key={tx.id}>
                                        <td className="text-muted small">{currentPage * PAGE_SIZE + idx + 1}</td>
                                        <td className="small">{formatDateTime(tx.createdAt)}</td>
                                        <td>
                                            <Badge bg={typeInfo.variant} className="px-2 py-1">
                                                {typeInfo.label}
                                            </Badge>
                                        </td>
                                        <td className={`text-end fw-bold ${isDeposit ? 'text-success' : 'text-danger'}`}>
                                            {isDeposit ? '+' : ''}{formatCurrency(tx.amount)}
                                        </td>
                                        <td className="text-end fw-medium">
                                            {formatCurrency(tx.balanceAfterTransaction)}
                                        </td>
                                        <td className="small text-muted">{tx.performedBy || '—'}</td>
                                    </tr>
                                );
                            })}
                        </tbody>
                    </Table>
                )}
            </Modal.Body>

            {totalPages > 1 && (
                <Modal.Footer className="border-top-0 justify-content-between">
                    <div className="text-muted small">
                        Trang {currentPage + 1} / {totalPages} — Tổng: {totalElements} giao dịch
                    </div>
                    <div className="d-flex gap-2">
                        <Button
                            variant="outline-secondary"
                            size="sm"
                            disabled={currentPage === 0}
                            onClick={() => fetchTransactions(currentPage - 1)}
                        >
                            ← Trước
                        </Button>
                        <Button
                            variant="outline-secondary"
                            size="sm"
                            disabled={currentPage >= totalPages - 1}
                            onClick={() => fetchTransactions(currentPage + 1)}
                        >
                            Tiếp →
                        </Button>
                    </div>
                </Modal.Footer>
            )}
        </Modal>
    );
};

export default TransactionHistoryModal;
