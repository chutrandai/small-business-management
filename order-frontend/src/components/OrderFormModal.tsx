import React, { useState, useEffect } from 'react';
import { Modal, Button, Form, Table, Row, Col, Alert } from 'react-bootstrap';
import type { CustomerResponse, OrderItemRequest, OrderRequest } from '../services/api';
import { customerApi, orderApi } from '../services/api';

interface OrderFormModalProps {
    show: boolean;
    onHide: () => void;
    onSuccess: () => void;
}

const OrderFormModal: React.FC<OrderFormModalProps> = ({ show, onHide, onSuccess }) => {
    const [customers, setCustomers] = useState<CustomerResponse[]>([]);
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState<string | null>(null);

    // Form states
    const [customerId, setCustomerId] = useState<number | ''>('');
    const [createdDate, setCreatedDate] = useState<string>(new Date().toISOString().split('T')[0]);
    const [items, setItems] = useState<OrderItemRequest[]>([
        { productName: '', quantity: 1, unitPrice: 0 }
    ]);

    useEffect(() => {
        if (show) {
            fetchCustomers();
            // Reset form
            setCustomerId('');
            setCreatedDate(new Date().toISOString().split('T')[0]);
            setItems([{ productName: '', quantity: 1, unitPrice: 0 }]);
            setError(null);
        }
    }, [show]);

    const fetchCustomers = async () => {
        try {
            const res = await customerApi.getAll();
            setCustomers(res.data);
        } catch (err) {
            console.error("Failed to load customers", err);
        }
    };

    const handleItemChange = (index: number, field: keyof OrderItemRequest, value: string | number) => {
        const newItems = [...items];
        newItems[index] = { ...newItems[index], [field]: value } as any;
        setItems(newItems);
    };

    const addItem = () => {
        setItems([...items, { productName: '', quantity: 1, unitPrice: 0 }]);
    };

    const removeItem = (index: number) => {
        if (items.length > 1) {
            const newItems = items.filter((_, i) => i !== index);
            setItems(newItems);
        }
    };

    const calculateTotal = () => {
        return items.reduce((acc, item) => acc + (item.quantity * item.unitPrice), 0);
    };

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault();
        setError(null);
        
        if (!customerId) {
            setError('Vui lòng chọn khách hàng');
            return;
        }

        if (items.some(i => !i.productName.trim() || i.quantity <= 0 || i.unitPrice < 0)) {
            setError('Dữ liệu sản phẩm không hợp lệ (tên không được trống, số lượng > 0, giá >= 0)');
            return;
        }

        try {
            setSubmitting(true);
            const payload: OrderRequest = {
                customerId: Number(customerId),
                createdDate,
                items
            };
            await orderApi.createOrder(payload);
            onSuccess();
        } catch (err: any) {
            setError(err.response?.data?.message || 'Có lỗi xảy ra khi tạo đơn hàng');
        } finally {
            setSubmitting(false);
        }
    };

    return (
        <Modal show={show} onHide={onHide} size="lg" backdrop="static">
            <Modal.Header closeButton>
                <Modal.Title>Tạo Đơn hàng Mới</Modal.Title>
            </Modal.Header>
            <Form onSubmit={handleSubmit}>
                <Modal.Body>
                    {error && <Alert variant="danger">{error}</Alert>}
                    
                    <Row className="mb-4">
                        <Col md={6}>
                            <Form.Group>
                                <Form.Label>Khách hàng <span className="text-danger">*</span></Form.Label>
                                <Form.Select 
                                    value={customerId} 
                                    onChange={(e) => setCustomerId(e.target.value ? Number(e.target.value) : '')}
                                    required
                                >
                                    <option value="">-- Chọn khách hàng --</option>
                                    {customers.map(c => (
                                        <option key={c.id} value={c.id}>{c.name} - {c.phone}</option>
                                    ))}
                                </Form.Select>
                            </Form.Group>
                        </Col>
                        <Col md={6}>
                            <Form.Group>
                                <Form.Label>Ngày tạo đơn <span className="text-danger">*</span></Form.Label>
                                <Form.Control 
                                    type="date"
                                    value={createdDate}
                                    onChange={(e) => setCreatedDate(e.target.value)}
                                    required
                                />
                            </Form.Group>
                        </Col>
                    </Row>

                    <h5 className="mb-3 text-primary border-bottom pb-2">Danh sách Hàng hóa</h5>
                    <Table bordered hover size="sm" className="mb-3">
                        <thead className="table-light">
                            <tr>
                                <th>Tên hàng hóa</th>
                                <th style={{ width: '15%' }}>Số lượng</th>
                                <th style={{ width: '20%' }}>Đơn giá (VNĐ)</th>
                                <th style={{ width: '20%' }}>Thành tiền</th>
                                <th style={{ width: '10%' }}></th>
                            </tr>
                        </thead>
                        <tbody>
                            {items.map((item, index) => (
                                <tr key={index}>
                                    <td>
                                        <Form.Control 
                                            size="sm"
                                            type="text" 
                                            placeholder="Tên SP"
                                            value={item.productName}
                                            onChange={(e) => handleItemChange(index, 'productName', e.target.value)}
                                            required
                                        />
                                    </td>
                                    <td>
                                        <Form.Control 
                                            size="sm"
                                            type="number" 
                                            min="0.01" step="0.01"
                                            value={item.quantity}
                                            onChange={(e) => handleItemChange(index, 'quantity', Number(e.target.value))}
                                            required
                                        />
                                    </td>
                                    <td>
                                        <Form.Control 
                                            size="sm"
                                            type="number" 
                                            min="0" step="1000"
                                            value={item.unitPrice}
                                            onChange={(e) => handleItemChange(index, 'unitPrice', Number(e.target.value))}
                                            required
                                        />
                                    </td>
                                    <td className="align-middle fw-bold text-end">
                                        {(item.quantity * item.unitPrice).toLocaleString('vi-VN')}
                                    </td>
                                    <td className="text-center align-middle">
                                        <Button 
                                            variant="outline-danger" 
                                            size="sm"
                                            onClick={() => removeItem(index)}
                                            disabled={items.length === 1}
                                        >
                                            <i className="bi bi-trash"></i> Xóa
                                        </Button>
                                    </td>
                                </tr>
                            ))}
                        </tbody>
                        <tfoot>
                            <tr>
                                <td colSpan={5}>
                                    <Button variant="outline-primary" size="sm" onClick={addItem}>
                                        <i className="bi bi-plus"></i> Thêm hàng hóa
                                    </Button>
                                </td>
                            </tr>
                        </tfoot>
                    </Table>

                    <div className="d-flex justify-content-end align-items-center mt-3 p-3 bg-light rounded">
                        <h5 className="mb-0 me-3">Tổng tiền:</h5>
                        <h4 className="mb-0 text-success fw-bold">{calculateTotal().toLocaleString('vi-VN')} VNĐ</h4>
                    </div>
                </Modal.Body>
                <Modal.Footer>
                    <Button variant="secondary" onClick={onHide} disabled={submitting}>Hủy</Button>
                    <Button variant="primary" type="submit" disabled={submitting}>
                        {submitting ? 'Đang lưu...' : 'Lưu Đơn hàng'}
                    </Button>
                </Modal.Footer>
            </Form>
        </Modal>
    );
};

export default OrderFormModal;
