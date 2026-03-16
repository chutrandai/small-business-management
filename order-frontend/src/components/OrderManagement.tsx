import React, { useState, useEffect } from 'react';
import { Button, Table, Form, Row, Col, Alert, Badge } from 'react-bootstrap';
import type { OrderResponse } from '../services/api';
import { orderApi } from '../services/api';
import OrderFormModal from './OrderFormModal';
import OrderDetailModal from './OrderDetailModal';

const OrderManagement: React.FC = () => {
    const [orders, setOrders] = useState<OrderResponse[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    // Filter states — draft = what user types, applied = what triggers API call
    const emptyFilters = { customerName: '', status: '', startDate: '', endDate: '' };
    const [draftFilters, setDraftFilters] = useState({ ...emptyFilters });
    const [appliedFilters, setAppliedFilters] = useState({ ...emptyFilters });

    const [showCreateModal, setShowCreateModal] = useState(false);
    const [detailOrder, setDetailOrder] = useState<OrderResponse | null>(null);

    // Bulk action states
    const [selectedOrders, setSelectedOrders] = useState<Set<number>>(new Set());
    const [bulkPayLoading, setBulkPayLoading] = useState(false);
    const [paymentMethod, setPaymentMethod] = useState('DIRECT');
    const [successMessage, setSuccessMessage] = useState<string | null>(null);

    const validOrderIds = orders.filter(o => o.status !== 'Paid').map(o => o.id);
    const isAllSelected = validOrderIds.length > 0 && validOrderIds.every(id => selectedOrders.has(id));

    const handleSelectAll = (e: React.ChangeEvent<HTMLInputElement>) => {
        if (e.target.checked) {
            setSelectedOrders(new Set(validOrderIds));
        } else {
            setSelectedOrders(new Set());
        }
    };

    const handleSelectRow = (id: number) => {
        const newSelected = new Set(selectedOrders);
        if (newSelected.has(id)) {
            newSelected.delete(id);
        } else {
            newSelected.add(id);
        }
        setSelectedOrders(newSelected);
    };

    const handleBulkPay = async () => {
        if (selectedOrders.size === 0) return;
        try {
            setBulkPayLoading(true);
            setError(null);
            setSuccessMessage(null);
            await orderApi.bulkPay(Array.from(selectedOrders), paymentMethod);
            setSuccessMessage(`Đã thanh toán thành công ${selectedOrders.size} đơn hàng`);
            setSelectedOrders(new Set());
            fetchOrders();
        } catch (err: any) {
            setError(err.response?.data?.message || 'Lỗi khi thanh toán đơn hàng');
        } finally {
            setBulkPayLoading(false);
        }
    };

    const totalSelectedAmount = orders
        .filter(o => selectedOrders.has(o.id))
        .reduce((sum, o) => sum + (o.totalAmount || 0), 0);

    const handleSearch = () => {
        setAppliedFilters({ ...draftFilters });
    };

    const handleResetFilters = () => {
        setDraftFilters({ ...emptyFilters });
        setAppliedFilters({ ...emptyFilters });
    };

    const fetchOrders = async () => {
        try {
            setLoading(true);
            const response = await orderApi.getOrders({ ...appliedFilters, page: 0, size: 50 });
            setOrders(response.data.content);
            setSelectedOrders(new Set());
            setError(null);
        } catch (err: any) {
            setError(err.response?.data?.message || 'Không thể tải danh sách đơn hàng');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchOrders();
    }, [appliedFilters]);

    return (
        <div className="mt-2">
            <div className="d-flex justify-content-between align-items-center mb-4">
                <h2 className="text-primary fw-bold">Quản lý Đơn hàng</h2>
                <Button variant="primary" onClick={() => setShowCreateModal(true)}>
                    <i className="bi bi-plus-circle me-2"></i> Tạo đơn hàng
                </Button>
            </div>

            {error && <Alert variant="danger" onClose={() => setError(null)} dismissible>{error}</Alert>}
            {successMessage && <Alert variant="success" onClose={() => setSuccessMessage(null)} dismissible>{successMessage}</Alert>}

            {selectedOrders.size > 0 && (
                <div className="card shadow-sm border-primary mb-4 p-3 bg-primary bg-opacity-10 sticky-top" style={{ top: '20px', zIndex: 1000 }}>
                    <div className="d-flex justify-content-between align-items-center flex-wrap gap-2">
                        <div>
                            <span className="fw-bold text-dark me-3">
                                <i className="bi bi-check2-square text-primary me-2"></i>
                                Đã chọn: <span className="text-primary">{selectedOrders.size}</span> đơn hàng
                            </span>
                            <span className="fw-bold text-dark">
                                Tổng tiền: <span className="text-danger">{totalSelectedAmount.toLocaleString('vi-VN')} VNĐ</span>
                            </span>
                        </div>
                        <div className="d-flex align-items-center gap-3">
                            <Form.Select
                                value={paymentMethod}
                                onChange={(e) => setPaymentMethod(e.target.value)}
                                style={{ minWidth: '220px' }}
                            >
                                <option value="DIRECT">Thanh toán trực tiếp</option>
                                <option value="CREDIT">Trừ vào khoản ứng trước</option>
                            </Form.Select>
                            <Button
                                variant="primary"
                                onClick={handleBulkPay}
                                disabled={bulkPayLoading}
                            >
                                {bulkPayLoading ? (
                                    <><span className="spinner-border spinner-border-sm me-2" /> Đang xử lý...</>
                                ) : (
                                    <><i className="bi bi-credit-card me-2"></i> Xác nhận quyết toán</>
                                )}
                            </Button>
                        </div>
                    </div>
                </div>
            )}

            <div className="card shadow-sm border-0 mb-4 p-3 bg-light">
                <Row className="g-3">
                    <Col md={3}>
                        <Form.Control
                            type="text"
                            placeholder="Tên khách hàng"
                            value={draftFilters.customerName}
                            onChange={(e) => setDraftFilters(prev => ({ ...prev, customerName: e.target.value }))}
                            onKeyDown={(e) => e.key === 'Enter' && handleSearch()}
                        />
                    </Col>
                    <Col md={2}>
                        <Form.Select
                            value={draftFilters.status}
                            onChange={(e) => setDraftFilters(prev => ({ ...prev, status: e.target.value }))}
                        >
                            <option value="">Tất cả trạng thái</option>
                            <option value="Unpaid">Chưa thanh toán</option>
                            <option value="Paid">Đã thanh toán</option>
                        </Form.Select>
                    </Col>
                    <Col md={2}>
                        <Form.Control
                            type="date"
                            placeholder="Từ ngày"
                            value={draftFilters.startDate}
                            onChange={(e) => setDraftFilters(prev => ({ ...prev, startDate: e.target.value }))}
                        />
                    </Col>
                    <Col md={2}>
                        <Form.Control
                            type="date"
                            placeholder="Đến ngày"
                            value={draftFilters.endDate}
                            onChange={(e) => setDraftFilters(prev => ({ ...prev, endDate: e.target.value }))}
                        />
                    </Col>
                    <Col md={3} className="d-flex gap-2">
                        <Button variant="primary" onClick={handleSearch} className="flex-grow-1">
                            🔍 Tìm kiếm
                        </Button>
                        <Button variant="outline-secondary" onClick={handleResetFilters}>
                            ✕ Xóa
                        </Button>
                    </Col>
                </Row>
            </div>

            <div className="card shadow-sm border-0">
                <div className="card-body p-0">
                    <Table responsive hover className="mb-0">
                        <thead className="table-light">
                            <tr>
                                <th style={{ width: '40px' }} className="text-center">
                                    <Form.Check
                                        type="checkbox"
                                        checked={isAllSelected}
                                        onChange={handleSelectAll}
                                        disabled={validOrderIds.length === 0}
                                        title="Chọn tất cả"
                                    />
                                </th>
                                {/* <th>#</th> */}
                                <th>Khách hàng (ID)</th>
                                <th>Ngày tạo</th>
                                <th>Số lượng SP</th>
                                <th>Trạng thái</th>
                                <th className="text-end">Tổng tiền (VNĐ)</th>
                                <th className="text-center">Chi tiết</th>
                            </tr>
                        </thead>
                        <tbody>
                            {loading ? (
                                <tr><td colSpan={8} className="text-center py-4">Đang tải...</td></tr>
                            ) : orders.length === 0 ? (
                                <tr><td colSpan={8} className="text-center py-4 text-muted">Chưa có đơn hàng nào</td></tr>
                            ) : (
                                orders.map((o) => (
                                    <tr key={o.id} className={selectedOrders.has(o.id) ? 'table-primary' : ''}>
                                        <td className="text-center">
                                            <Form.Check
                                                type="checkbox"
                                                checked={selectedOrders.has(o.id)}
                                                onChange={() => handleSelectRow(o.id)}
                                                disabled={o.status === 'Paid'}
                                            />
                                        </td>
                                        {/* <td>{o.id}</td> */}
                                        <td>{o.customerName}</td>
                                        <td>{o.createdDate}</td>
                                        <td>{o.items?.length || 0}</td>
                                        <td>
                                            <Badge bg={o.status === 'Paid' ? 'success' : 'warning'}>
                                                {o.status === 'Paid' ? 'Đã báo cáo / Thanh toán' : 'Chưa thanh toán'}
                                            </Badge>
                                        </td>
                                        <td className="text-end text-primary fw-bold">
                                            {o.totalAmount?.toLocaleString('vi-VN')}
                                        </td>
                                        <td className="text-center">
                                            <Button
                                                variant="outline-info"
                                                size="sm"
                                                onClick={() => setDetailOrder(o)}
                                                title="Xem chi tiết"
                                            >
                                                <i className="bi bi-eye"></i>
                                            </Button>
                                        </td>
                                    </tr>
                                ))
                            )}
                        </tbody>
                    </Table>
                </div>
            </div>

            <OrderFormModal
                show={showCreateModal}
                onHide={() => setShowCreateModal(false)}
                onSuccess={() => {
                    setShowCreateModal(false);
                    fetchOrders();
                }}
            />

            <OrderDetailModal
                order={detailOrder}
                show={detailOrder !== null}
                onHide={() => setDetailOrder(null)}
            />
        </div>
    );
};

export default OrderManagement;
