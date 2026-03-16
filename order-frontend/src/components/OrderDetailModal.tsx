import React from 'react';
import { Modal, Badge, Table, Row, Col } from 'react-bootstrap';
import type { OrderResponse } from '../services/api';

interface OrderDetailModalProps {
    order: OrderResponse | null;
    show: boolean;
    onHide: () => void;
}

const statusLabel = (status: string) => {
    if (status === 'Paid') return { label: 'Đã thanh toán', bg: 'success' };
    return { label: 'Chưa thanh toán', bg: 'warning' };
};

const formatCurrency = (amount: number) =>
    amount?.toLocaleString('vi-VN') + ' ₫';

const formatDate = (dateStr: string) => {
    if (!dateStr) return '—';
    // Try parsing as ISO or plain date
    const d = new Date(dateStr);
    if (!isNaN(d.getTime())) {
        return d.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' });
    }
    return dateStr;
};

const OrderDetailModal: React.FC<OrderDetailModalProps> = ({ order, show, onHide }) => {
    if (!order) return null;

    const status = statusLabel(order.status);

    return (
        <Modal show={show} onHide={onHide} size="lg" centered>
            <Modal.Header closeButton className="border-0 pb-0">
                <Modal.Title className="fw-bold text-primary d-flex align-items-center gap-2">
                    <i className="bi bi-receipt-cutoff"></i>
                    Chi tiết đơn hàng #{order.id}
                </Modal.Title>
            </Modal.Header>

            <Modal.Body className="pt-2">
                {/* Status banner */}
                <div
                    className={`rounded-3 p-3 mb-4 d-flex align-items-center gap-2 ${order.status === 'Paid'
                            ? 'bg-success bg-opacity-10 border border-success border-opacity-25'
                            : 'bg-warning bg-opacity-10 border border-warning border-opacity-25'
                        }`}
                >
                    <Badge bg={status.bg} className="fs-6 px-3 py-2">
                        {status.label}
                    </Badge>
                    <span className="text-muted small ms-auto">
                        Cập nhật lần cuối: {formatDate(order.createdAt)}
                    </span>
                </div>

                {/* Order Info */}
                <Row className="g-3 mb-4">
                    <Col sm={6}>
                        <div className="p-3 rounded-3 bg-light border h-100">
                            <div className="text-muted small mb-1 fw-semibold text-uppercase tracking-wide">
                                <i className="bi bi-person me-1"></i> Khách hàng
                            </div>
                            <div className="fw-bold fs-5 text-dark">#{order.customerId}</div>
                        </div>
                    </Col>
                    <Col sm={6}>
                        <div className="p-3 rounded-3 bg-light border h-100">
                            <div className="text-muted small mb-1 fw-semibold text-uppercase tracking-wide">
                                <i className="bi bi-calendar3 me-1"></i> Ngày đặt hàng
                            </div>
                            <div className="fw-bold fs-5 text-dark">{formatDate(order.createdDate)}</div>
                        </div>
                    </Col>
                    <Col sm={6}>
                        <div className="p-3 rounded-3 bg-light border h-100">
                            <div className="text-muted small mb-1 fw-semibold text-uppercase tracking-wide">
                                <i className="bi bi-box-seam me-1"></i> Số sản phẩm
                            </div>
                            <div className="fw-bold fs-5 text-dark">{order.items?.length || 0} sản phẩm</div>
                        </div>
                    </Col>
                    <Col sm={6}>
                        <div className="p-3 rounded-3 bg-primary bg-opacity-10 border border-primary border-opacity-25 h-100">
                            <div className="text-muted small mb-1 fw-semibold text-uppercase tracking-wide">
                                <i className="bi bi-cash-coin me-1"></i> Tổng tiền
                            </div>
                            <div className="fw-bold fs-4 text-primary">{formatCurrency(order.totalAmount)}</div>
                        </div>
                    </Col>
                </Row>

                {/* Order Items */}
                <div>
                    <h6 className="fw-bold text-dark mb-3 d-flex align-items-center gap-2">
                        <i className="bi bi-list-ul text-primary"></i>
                        Danh sách sản phẩm
                    </h6>
                    <div className="rounded-3 overflow-hidden border">
                        <Table className="mb-0" hover>
                            <thead className="table-light">
                                <tr>
                                    <th className="ps-3" style={{ width: '40px' }}>#</th>
                                    <th>Tên sản phẩm</th>
                                    <th className="text-center">Số lượng</th>
                                    <th className="text-end">Đơn giá</th>
                                    <th className="text-end pe-3">Thành tiền</th>
                                </tr>
                            </thead>
                            <tbody>
                                {order.items && order.items.length > 0 ? (
                                    order.items.map((item, idx) => (
                                        <tr key={item.id}>
                                            <td className="ps-3 text-muted">{idx + 1}</td>
                                            <td className="fw-medium">{item.productName}</td>
                                            <td className="text-center">
                                                <span className="badge bg-secondary bg-opacity-15 text-dark px-2 py-1">
                                                    {item.quantity}
                                                </span>
                                            </td>
                                            <td className="text-end text-muted">{formatCurrency(item.unitPrice)}</td>
                                            <td className="text-end pe-3 fw-semibold text-primary">
                                                {formatCurrency(item.quantity * item.unitPrice)}
                                            </td>
                                        </tr>
                                    ))
                                ) : (
                                    <tr>
                                        <td colSpan={5} className="text-center text-muted py-3">
                                            Không có sản phẩm nào
                                        </td>
                                    </tr>
                                )}
                            </tbody>
                            {order.items && order.items.length > 0 && (
                                <tfoot className="table-light">
                                    <tr>
                                        <td colSpan={4} className="text-end fw-bold ps-3">Tổng cộng:</td>
                                        <td className="text-end pe-3 fw-bold fs-5 text-primary">
                                            {formatCurrency(order.totalAmount)}
                                        </td>
                                    </tr>
                                </tfoot>
                            )}
                        </Table>
                    </div>
                </div>
            </Modal.Body>

            <Modal.Footer className="border-0 pt-0">
                <button className="btn btn-outline-secondary" onClick={onHide}>
                    <i className="bi bi-x-lg me-1"></i> Đóng
                </button>
            </Modal.Footer>
        </Modal>
    );
};

export default OrderDetailModal;
